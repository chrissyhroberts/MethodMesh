package com.example.methodmesh.modules.multicounter

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MulticounterStateTest {
    @Test
    fun `count changes honour step and negative policy`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count", "entity_count" to "2", "entity_names" to "Alice|Bob", "step" to "2"),
            nowRealtimeMs = 100L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )

        val incremented = state.changeValue(0, 1, 200L, "2026-01-01T00:00:01Z")
        assertEquals(2, incremented.entities[0].value)
        val decremented = incremented.changeValue(0, -1, 300L, "2026-01-01T00:00:02Z")
        assertEquals(0, decremented.entities[0].value)
        assertEquals(3, decremented.events.size)
    }

    @Test
    fun `staggered start becomes running at its scheduled boundary`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "time", "entity_count" to "2", "stagger_seconds" to "1"),
            nowRealtimeMs = 1_000L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )
        val scheduled = state.startAll(1_000L, "2026-01-01T00:00:01Z")
        assertNotNull(scheduled.entities[1].pendingStartRealtimeMs)
        assertNull(scheduled.entities[1].runningSinceRealtimeMs)

        val normalized = scheduled.normalize(2_000L, "2026-01-01T00:00:02Z")
        assertNull(normalized.entities[1].pendingStartRealtimeMs)
        assertEquals(2_000L, normalized.entities[1].runningSinceRealtimeMs)
        assertTrue(normalized.events.any { it.eventType == "timer_started" })
    }

    @Test
    fun `finish pauses timers and survives json round trip`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_time", "entity_count" to "1", "entity_names" to "Sample"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        ).changeValue(0, 1, 10L, "2026-01-01T00:00:01Z").startAll(20L, "2026-01-01T00:00:02Z")

        val finished = state.finish(1_020L, "2026-01-01T00:00:03Z")
        assertTrue(finished.events.any { it.eventType == "session_finished" })
        assertTrue(finished.entities[0].elapsedMs >= 1_000L)
        assertFalse(finished.hasActiveTimers)

        val restored = MulticounterSessionState.fromJson(finished.toJson())
        assertEquals(finished.entities, restored.entities)
        assertEquals(finished.events, restored.events)
        assertEquals("Sample 1 · 00:01.0", restored.resultText(1_020L))
    }

    @Test
    fun `event log declares truncation after retention limit`() {
        var state = MulticounterSessionState.create(
            mapOf("mode" to "count", "entity_count" to "1", "allow_negative" to "true"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )
        repeat(5_001) { index ->
            state = state.changeValue(0, 1, index.toLong(), "2026-01-01T00:00:00Z")
        }
        val audit = JSONObject(state.auditJson(5_001L, "2026-01-01T00:01:00Z"))
        assertEquals(5_000, audit.getInt("retained_event_count"))
        assertEquals(2, audit.getInt("dropped_event_count"))
        assertTrue(audit.getBoolean("event_log_truncated"))
    }

    @Test
    fun `count and duration records each independent event and preserves total`() {
        val state = MulticounterSessionState.create(
            mapOf(
                "mode" to "count_and_duration",
                "entity_count" to "2",
                "entity_names" to "Fly A|Fly B",
                "duration_mode" to "both"
            ),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )
        val afterA = state.toggleTimer(0, 100L, "2026-01-01T00:00:00.1Z")
            .toggleTimer(0, 10_100L, "2026-01-01T00:00:10.1Z")
            .toggleTimer(0, 20_100L, "2026-01-01T00:00:20.1Z")
            .toggleTimer(0, 44_100L, "2026-01-01T00:00:44.1Z")

        assertEquals(2, afterA.entities[0].value)
        assertEquals(listOf(10_000L, 24_000L), afterA.entities[0].durationIntervalsMs)
        assertEquals(34_000L, afterA.entities[0].elapsedMs)
        assertEquals(0, afterA.entities[1].value)
        assertTrue(afterA.resultText(44_100L).contains("10.0"))
        assertTrue(afterA.entitiesJson(44_100L).contains("duration_intervals_ms"))
    }

    @Test
    fun `experiment deadline pauses active duration timers`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "1", "experiment_duration_seconds" to "10"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        ).startExperiment(0L).toggleTimer(0, 1_000L, "2026-01-01T00:00:01Z")

        val expired = state.normalize(11_000L, "2026-01-01T00:00:11Z")
        assertFalse(expired.hasActiveTimers)
        assertEquals(1, expired.entities[0].value)
        assertEquals(9_000L, expired.entities[0].elapsedMs)
        assertTrue(expired.events.any { it.eventType == "experiment_expired" })
    }

    @Test
    fun `tap and hold both count while hold records one interval`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "2", "experiment_duration_seconds" to "10"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        ).startExperiment(0L)
        val held = state.recordObservationTap(0, 100L)
            .beginObservation(0, 1_000L)
            .endObservation(0, 4_000L)

        assertEquals(2, held.entities[0].value)
        assertEquals(listOf(1L, 3_000L), held.entities[0].durationIntervalsMs)
        assertEquals(3_001L, held.entities[0].elapsedMs)
        assertEquals(0, held.entities[1].value)
    }

    @Test
    fun `experiment lock rejects new tap`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "1", "experiment_duration_seconds" to "1"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        ).startExperiment(0L)
        val locked = state.recordObservationTap(0, 1_001L)
        assertEquals(0, locked.entities[0].value)
        assertTrue(locked.isExperimentLocked(1_001L))
    }

    @Test
    fun `persistent toggle and hot observation cannot overlap`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "1"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )
        val persistent = state.togglePersistentObservation(0, 1_000L)
        val blockedHot = persistent.beginObservation(0, 2_000L)
        assertEquals(MulticounterSessionState.SOURCE_PERSISTENT, blockedHot.entities[0].activeObservationSource)
        assertEquals(1, blockedHot.entities[0].value)

        val stopped = blockedHot.togglePersistentObservation(0, 4_000L)
        val hot = stopped.beginObservation(0, 5_000L)
        assertEquals(MulticounterSessionState.SOURCE_HOT, hot.entities[0].activeObservationSource)
        assertEquals(2, hot.entities[0].value)
    }

    @Test
    fun `json output format exposes combined machine readable export`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "1", "output_format" to "json"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        ).recordObservationTap(0, 100L, 25L)
        val fields = As100MulticounterMethod.fieldsFor(state, 100L, "2026-01-01T00:00:01Z")
        val export = JSONObject(fields[MulticounterFields.EXPORT_JSON]!!)
        assertEquals("methodmesh.multicounter.export.v1", export.getString("schema"))
        assertEquals(fields[MulticounterFields.EXPORT_JSON], fields[MulticounterFields.RESULT])
        assertTrue(export.has("entities"))
        assertTrue(export.has("audit"))
    }

    @Test
    fun `all on starts every idle persistent observation at one instant`() {
        val state = MulticounterSessionState.create(
            mapOf("mode" to "count_and_duration", "entity_count" to "3"),
            nowRealtimeMs = 0L,
            startedTimeIso = "2026-01-01T00:00:00Z"
        )
        val allOn = state.startAllPersistentObservations(5_000L)
        assertEquals(listOf(5_000L, 5_000L, 5_000L), allOn.entities.map { it.runningSinceRealtimeMs })
        assertEquals(listOf(1, 1, 1), allOn.entities.map { it.value })

        val oneStopped = allOn.togglePersistentObservation(1, 8_000L)
        assertEquals(3_000L, oneStopped.entities[1].durationIntervalsMs.single())
        assertEquals(5_000L, oneStopped.entities[0].runningSinceRealtimeMs)
        assertEquals(5_000L, oneStopped.entities[2].runningSinceRealtimeMs)
    }
}
