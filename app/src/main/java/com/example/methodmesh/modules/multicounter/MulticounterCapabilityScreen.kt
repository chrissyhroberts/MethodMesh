package com.example.methodmesh.modules.multicounter

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.transport.OutputFormatter
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenContext
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenScaffold
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenSpec
import com.example.methodmesh.transport.workflow.ui.rememberRetainedExecutionResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import kotlin.math.ceil

object MulticounterCapabilityScreen : CapabilityScreenSpec {
    override val capabilityId = As100MulticounterMethod.ID
    override val title = "Multi-counter"
    override val description = "Compact counts, score tallies and per-entity timers."

    @Composable
    override fun Render(
        context: CapabilityScreenContext,
        onBack: () -> Unit,
        onConfirmed: (ExecutionResult) -> Unit,
        onCancel: () -> Unit
    ) {
        fun configured(key: String, fallback: String): String =
            context.action.settings[key] ?: context.action.settings["input_$key"] ?: fallback

        var mode by rememberSaveable { mutableStateOf(MulticounterSessionState.MODE_COUNT_AND_DURATION) }
        var entityCount by rememberSaveable { mutableStateOf(configured("entity_count", "2")) }
        var entityNames by rememberSaveable { mutableStateOf(configured("entity_names", "")) }
        var counterStart by rememberSaveable { mutableStateOf(configured("counter_start", "0")) }
        var step by rememberSaveable { mutableStateOf(configured("step", "1")) }
        var allowNegative by rememberSaveable { mutableStateOf(configured("allow_negative", "false").toBooleanStrictOrNull() ?: false) }
        var showTotal by rememberSaveable { mutableStateOf(configured("show_total", "false").toBooleanStrictOrNull() ?: false) }
        var showLeader by rememberSaveable { mutableStateOf(configured("show_leader", "false").toBooleanStrictOrNull() ?: false) }
        var timerMode by rememberSaveable { mutableStateOf(configured("timer_mode", MulticounterSessionState.TIMER_STOPWATCH)) }
        var countdownSeconds by rememberSaveable { mutableStateOf(configured("countdown_seconds", "60")) }
        var staggerSeconds by rememberSaveable { mutableStateOf(configured("stagger_seconds", "0")) }
        var timerPrecision by rememberSaveable { mutableStateOf(configured("timer_precision", MulticounterSessionState.PRECISION_TENTHS)) }
        var durationMode by rememberSaveable { mutableStateOf(configured("duration_mode", MulticounterSessionState.DURATION_BOTH)) }
        var experimentDurationSeconds by rememberSaveable { mutableStateOf(configured("experiment_duration_seconds", "0")) }
        var controlMode by rememberSaveable { mutableStateOf(configured("control_mode", MulticounterSessionState.CONTROL_HOTSWITCH)) }
        var outputFormat by rememberSaveable { mutableStateOf(configured("output_format", MulticounterSessionState.OUTPUT_HUMAN)) }

        val autoStart = context.startsImmediately && (!context.isNativePresetRun || context.runtimeInputFields.isEmpty())
        var sessionStarted by rememberSaveable(context.action.canonicalId) { mutableStateOf(autoStart) }
        var sessionJson by rememberSaveable(context.action.canonicalId) { mutableStateOf("") }
        var hasFinishedSession by rememberSaveable(context.action.canonicalId) { mutableStateOf(false) }
        var result by rememberRetainedExecutionResult(context.action.canonicalId)
        var nowRealtimeMs by remember { mutableStateOf(SystemClock.elapsedRealtime()) }

        fun currentSettings(): Map<String, String> = linkedMapOf(
            // The observation board is the single action surface: every entity
            // supports count, timed hot-switch events, and a persistent toggle.
            "mode" to MulticounterSessionState.MODE_COUNT_AND_DURATION,
            "entity_count" to entityCount,
            "entity_names" to entityNames,
            "counter_start" to counterStart,
            "step" to step,
            "allow_negative" to allowNegative.toString(),
            "show_total" to showTotal.toString(),
            "show_leader" to showLeader.toString(),
            "timer_mode" to timerMode,
            "countdown_seconds" to countdownSeconds,
            "stagger_seconds" to staggerSeconds,
            "timer_precision" to timerPrecision,
            "duration_mode" to durationMode,
            "experiment_duration_seconds" to experimentDurationSeconds,
            "control_mode" to controlMode,
            "output_format" to outputFormat
        )

        fun executionFor(values: Map<String, String>): ExecutionResult {
            val request = As100MulticounterMethod.request(
                action = As100MulticounterMethod.ID,
                context = context.request.invocationContext.asMap(As100MulticounterMethod.ID) + context.action.settings + currentSettings(),
                signals = emptyList(),
                inputs = emptyList()
            )
            return As100MulticounterMethod.result(request, values, context.request.invocationContext)
        }

        fun createSession() {
            val now = SystemClock.elapsedRealtime()
            nowRealtimeMs = now
            val state = MulticounterSessionState.create(currentSettings(), now, Instant.now().toString())
            sessionJson = state.toJson()
            hasFinishedSession = false
            result = null
            sessionStarted = true
        }

        fun updateState(transform: (MulticounterSessionState, Long, String) -> MulticounterSessionState) {
            if (sessionJson.isBlank() || hasFinishedSession || result != null) return
            val now = SystemClock.elapsedRealtime()
            val wall = Instant.now().toString()
            nowRealtimeMs = now
            val state = runCatching { MulticounterSessionState.fromJson(sessionJson) }.getOrNull() ?: return
            sessionJson = transform(state, now, wall).toJson()
        }

        fun finishSession() {
            if (sessionJson.isBlank() || hasFinishedSession || result != null) return
            val now = SystemClock.elapsedRealtime()
            val finishedIso = Instant.now().toString()
            nowRealtimeMs = now
            val state = MulticounterSessionState.fromJson(sessionJson).finish(now, finishedIso)
            val fields = As100MulticounterMethod.fieldsFor(state, now, finishedIso)
            result = executionFor(fields)
            hasFinishedSession = true
            // The immutable final snapshot is in the retained execution. Do not
            // duplicate its potentially large audit/event log in saved state.
            sessionJson = ""
        }

        LaunchedEffect(
            mode, entityCount, entityNames, counterStart, step, allowNegative,
            showTotal, showLeader, timerMode, countdownSeconds, staggerSeconds, timerPrecision,
            durationMode, experimentDurationSeconds, controlMode, outputFormat
        ) {
            if (!sessionStarted) context.onSettingsChanged(currentSettings())
        }

        LaunchedEffect(sessionStarted, sessionJson, hasFinishedSession) {
            if (sessionStarted && sessionJson.isBlank() && !hasFinishedSession) createSession()
        }

        // Update visible time without serialising the session on every tick. State JSON
        // changes only when a scheduled timer starts or a countdown expires.
        LaunchedEffect(sessionStarted, sessionJson, timerPrecision, hasFinishedSession) {
            if (!sessionStarted || sessionJson.isBlank() || hasFinishedSession) return@LaunchedEffect
            while (true) {
                val observed = runCatching { MulticounterSessionState.fromJson(sessionJson) }.getOrNull() ?: break
                if (observed.isExperimentWaiting(nowRealtimeMs)) break
                if (!observed.hasActiveTimers && (!observed.hasExperimentTimer || observed.experimentRemainingMs(nowRealtimeMs) == 0L)) break
                delay(if (timerPrecision == MulticounterSessionState.PRECISION_TENTHS) 100L else 250L)
                val now = SystemClock.elapsedRealtime()
                nowRealtimeMs = now
                // A button callback may have changed sessionJson while this
                // coroutine was asleep. Always normalize the newest snapshot;
                // never write a value derived from the pre-delay snapshot.
                val latestJson = sessionJson
                val latest = runCatching { MulticounterSessionState.fromJson(latestJson) }.getOrNull() ?: break
                val next = latest.normalize(now, Instant.now().toString()).toJson()
                if (next != latestJson) {
                    sessionJson = next
                    break
                }
            }
        }

        if (hasFinishedSession && result == null) {
            // A saved final readout is not the original execution envelope.
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Finished session unavailable")
                Text("The previous execution could not be restored after restart. Start a new session to record a new result.")
                Button(onClick = {
                    hasFinishedSession = false
                    sessionJson = ""
                    sessionStarted = false
                }) { Text("Start new session") }
                OutlinedButton(onClick = onCancel) { Text("Close") }
            }
            return
        }

        CapabilityScreenScaffold(
            title = title,
            capabilityId = capabilityId,
            context = context,
            canGoBack = context.stepNumber > 1,
            capturedResult = result,
            resultPreview = result?.let { OutputFormatter.fields(it, includeProvenance = false) }.orEmpty(),
            onBack = onBack,
            onRetry = {
                result = null
                hasFinishedSession = false
                sessionJson = ""
                sessionStarted = false
            },
            onConfirm = { result?.let(onConfirmed) },
            onCancel = onCancel
        ) {
            if (!sessionStarted) {
                SetupPanel(
                    context = context,
                    mode = mode,
                    onMode = { mode = it },
                    entityCount = entityCount,
                    onEntityCount = { entityCount = it.filter(Char::isDigit).take(2) },
                    entityNames = entityNames,
                    onEntityNames = { entityNames = it },
                    counterStart = counterStart,
                    onCounterStart = { counterStart = it.integerText() },
                    step = step,
                    onStep = { step = it.filter(Char::isDigit) },
                    allowNegative = allowNegative,
                    onAllowNegative = { allowNegative = it },
                    showTotal = showTotal,
                    onShowTotal = { showTotal = it },
                    showLeader = showLeader,
                    onShowLeader = { showLeader = it },
                    timerMode = timerMode,
                    onTimerMode = { timerMode = it },
                    countdownSeconds = countdownSeconds,
                    onCountdownSeconds = { countdownSeconds = it.filter(Char::isDigit) },
                    staggerSeconds = staggerSeconds,
                    onStaggerSeconds = { staggerSeconds = it.filter(Char::isDigit) },
                    timerPrecision = timerPrecision,
                    onTimerPrecision = { timerPrecision = it },
                    durationMode = durationMode,
                    onDurationMode = { durationMode = it },
                    experimentDurationSeconds = experimentDurationSeconds,
                    onExperimentDurationSeconds = { experimentDurationSeconds = it.filter(Char::isDigit) },
                    controlMode = controlMode,
                    onControlMode = { controlMode = it },
                    outputFormat = outputFormat,
                    onOutputFormat = { outputFormat = it },
                    onStart = { createSession() }
                )
            } else if (sessionJson.isNotBlank()) {
                val state = runCatching { MulticounterSessionState.fromJson(sessionJson) }.getOrNull()
                if (state == null) {
                    Text("Counter state could not be restored.", color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        sessionStarted = false
                        sessionJson = ""
                    }, modifier = Modifier.fillMaxWidth()) { Text("Restart") }
                } else {
                    ObservationBoard(
                        state = state,
                        controlMode = controlMode,
                        nowRealtimeMs = nowRealtimeMs,
                        onTap = { index, duration -> updateState { s, now, wall -> s.recordObservationTap(index, now, duration, wall) } },
                        onHoldStart = { index, startedAt -> updateState { s, now, wall -> s.beginObservation(entityIndex = index, nowRealtimeMs = now, observationStartRealtimeMs = startedAt, wallTimeIso = wall) } },
                        onHoldEnd = { index -> updateState { s, now, wall -> s.endObservation(index, now, wall) } },
                        onTogglePersistent = { index -> updateState { s, now, wall -> s.togglePersistentObservation(index, now, wall) } },
                        onAllOn = { updateState { s, now, wall -> s.startAllPersistentObservations(now, wall) } },
                        onStartExperiment = { updateState { s, now, wall -> s.startExperiment(now, wall) } },
                        onFinish = { finishSession() }
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupPanel(
    context: CapabilityScreenContext,
    mode: String,
    onMode: (String) -> Unit,
    entityCount: String,
    onEntityCount: (String) -> Unit,
    entityNames: String,
    onEntityNames: (String) -> Unit,
    counterStart: String,
    onCounterStart: (String) -> Unit,
    step: String,
    onStep: (String) -> Unit,
    allowNegative: Boolean,
    onAllowNegative: (Boolean) -> Unit,
    showTotal: Boolean,
    onShowTotal: (Boolean) -> Unit,
    showLeader: Boolean,
    onShowLeader: (Boolean) -> Unit,
    timerMode: String,
    onTimerMode: (String) -> Unit,
    countdownSeconds: String,
    onCountdownSeconds: (String) -> Unit,
    staggerSeconds: String,
    onStaggerSeconds: (String) -> Unit,
    timerPrecision: String,
    onTimerPrecision: (String) -> Unit,
    durationMode: String,
    onDurationMode: (String) -> Unit,
    experimentDurationSeconds: String,
    onExperimentDurationSeconds: (String) -> Unit,
    controlMode: String,
    onControlMode: (String) -> Unit,
    outputFormat: String,
    onOutputFormat: (String) -> Unit,
    onStart: () -> Unit
) {
    Text("Set up an observation board", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text("Each entity gets one large pad. Tap it for a count; hold it while the behaviour is happening and release to save the duration.", style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(10.dp))

    if (context.settingShouldBeShown("entity_count")) {
        OutlinedTextField(
            value = entityCount,
            onValueChange = onEntityCount,
            label = { Text("Number of entities") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
    if (context.settingShouldBeShown("entity_names")) {
        OutlinedTextField(
            value = entityNames,
            onValueChange = onEntityNames,
            label = { Text("Names — Alice|Bob|Charlie") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

    Text("Entities", style = MaterialTheme.typography.labelLarge)
    Text("Use | between names, for example Fly 1|Fly 2|Fly 3.", style = MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(8.dp))
    if (context.settingShouldBeShown("control_mode")) {
        CompactChoice(
            label = "Control style",
            value = controlMode,
            options = listOf(
                MulticounterSessionState.CONTROL_HOTSWITCH to "Hotswitch",
                MulticounterSessionState.CONTROL_TOGGLE to "Toggle",
                MulticounterSessionState.CONTROL_BOTH to "Both"
            ),
            onSelected = onControlMode
        )
    }
    if (context.settingShouldBeShown("output_format")) {
        CompactChoice(
            label = "Result format",
            value = outputFormat,
            options = listOf(
                MulticounterSessionState.OUTPUT_HUMAN to "Summary",
                MulticounterSessionState.OUTPUT_JSON to "JSON"
            ),
            onSelected = onOutputFormat
        )
    }
    if (context.settingShouldBeShown("experiment_duration_seconds")) {
        OutlinedTextField(
            experimentDurationSeconds,
            onExperimentDurationSeconds,
            label = { Text("Experiment duration (seconds, optional)") },
            supportingText = { Text("When it reaches zero, all pads lock and active holds are closed.") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

    Spacer(Modifier.height(10.dp))
    Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("Start session") }
}

@Composable
private fun ObservationBoard(
    state: MulticounterSessionState,
    controlMode: String,
    nowRealtimeMs: Long,
    onTap: (Int, Long) -> Unit,
    onHoldStart: (Int, Long) -> Unit,
    onHoldEnd: (Int) -> Unit,
    onTogglePersistent: (Int) -> Unit,
    onAllOn: () -> Unit,
    onStartExperiment: () -> Unit,
    onFinish: () -> Unit
) {
    val locked = state.isExperimentLocked(nowRealtimeMs)
    val waiting = state.isExperimentWaiting(nowRealtimeMs)
    val controlsLocked = locked || waiting
    Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Tap / hold", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (state.hasExperimentTimer) {
            Text(
                MulticounterSessionState.formatDuration(state.experimentRemainingMs(nowRealtimeMs), state.timerPrecision),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = if (locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            if (waiting) {
                Button(onClick = onStartExperiment, modifier = Modifier.fillMaxWidth()) { Text("Start experiment") }
            } else {
                Text(if (locked) "EXPERIMENT COMPLETE" else "EXPERIMENT RUNNING", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        }
        Text(
            when {
                locked -> "Experiment complete — controls locked."
                waiting -> "Press Start experiment before recording."
                else -> "Left ON/OFF = persistent timer · right HOTSWITCH = timed event"
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (controlMode == MulticounterSessionState.CONTROL_TOGGLE || controlMode == MulticounterSessionState.CONTROL_BOTH) {
            Button(onClick = onAllOn, enabled = !controlsLocked, modifier = Modifier.fillMaxWidth()) {
                Text("ALL ON · start every idle entity")
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 440.dp, max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            state.entities.chunked(2).forEachIndexed { rowIndex, pair ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEachIndexed { pairIndex, entity ->
                        ObservationRow(
                            state = state,
                            controlMode = controlMode,
                            entity = entity,
                            index = rowIndex * 2 + pairIndex,
                            nowRealtimeMs = nowRealtimeMs,
                    locked = controlsLocked,
                            onTap = onTap,
                            onHoldStart = onHoldStart,
                            onHoldEnd = onHoldEnd,
                            onTogglePersistent = onTogglePersistent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Finish session") }
    }
}

@Composable
private fun ObservationRow(
    state: MulticounterSessionState,
    controlMode: String,
    entity: MulticounterEntity,
    index: Int,
    nowRealtimeMs: Long,
    locked: Boolean,
    onTap: (Int, Long) -> Unit,
    onHoldStart: (Int, Long) -> Unit,
    onHoldEnd: (Int) -> Unit,
    onTogglePersistent: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember(entity.runningSinceRealtimeMs, locked) { mutableStateOf(false) }
    val running = entity.runningSinceRealtimeMs != null
    val persistentRunning = entity.activeObservationSource == MulticounterSessionState.SOURCE_PERSISTENT
    val hotRunning = running && !persistentRunning
    val hotRunningState by rememberUpdatedState(hotRunning)
    val showToggle = controlMode == MulticounterSessionState.CONTROL_TOGGLE || controlMode == MulticounterSessionState.CONTROL_BOTH
    val showHot = controlMode == MulticounterSessionState.CONTROL_HOTSWITCH || controlMode == MulticounterSessionState.CONTROL_BOTH
    val total = MulticounterSessionState.formatDuration(state.currentElapsedMs(entity, nowRealtimeMs), state.timerPrecision)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
            if (showToggle) {
                Button(
                onClick = {
                    if (!locked) {
                        if (hotRunning) onHoldEnd(index) else onTogglePersistent(index)
                    }
                },
                enabled = !locked,
                modifier = Modifier.weight(if (showHot) 0.46f else 1f).heightIn(min = 100.dp),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        persistentRunning -> MaterialTheme.colorScheme.primary
                        hotRunning -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = when {
                        persistentRunning -> MaterialTheme.colorScheme.onPrimary
                        hotRunning -> MaterialTheme.colorScheme.onError
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(entity.label, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (persistentRunning || hotRunning) "stop" else "start", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                }
                }
            }
            if (showHot) {
                Surface(
                modifier = Modifier
                    .weight(if (showToggle) 0.54f else 1f)
                    .heightIn(min = 100.dp)
                    .border(3.dp, if (hotRunning || pressed) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(18.dp))
                    .semantics { contentDescription = "${entity.label} hot switch, count ${entity.value}" }
                    .pointerInput(index, locked, persistentRunning) {
                        awaitEachGesture {
                    // Keep the pointer identity that entered this pad. The
                    // stock tap detector can finish a gesture when another
                    // finger changes state; that makes a third simultaneous
                    // touch appear to release the first pad.
                    val first = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            if (locked || persistentRunning) return@awaitEachGesture
                            first.consume()
                            if (hotRunningState) {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val primary = event.changes.firstOrNull { it.id == first.id }
                                    if (primary == null || !primary.pressed) break
                                    primary.consume()
                                }
                                onHoldEnd(index)
                                return@awaitEachGesture
                            }
                            val downRealtimeMs = SystemClock.elapsedRealtime()
                    var releasedBeforeHoldThreshold = false
                    val thresholdResult = withTimeoutOrNull(300L) {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val primary = event.changes.firstOrNull { it.id == first.id }
                            if (primary == null || !primary.pressed) {
                                releasedBeforeHoldThreshold = true
                                break
                            }
                            primary.consume()
                        }
                    }
                            val held = thresholdResult == null && !releasedBeforeHoldThreshold
                            val upRealtimeMs = SystemClock.elapsedRealtime()
                            if (!held) {
                                onTap(index, (upRealtimeMs - downRealtimeMs).coerceAtLeast(1L))
                                return@awaitEachGesture
                            }
                            onHoldStart(index, downRealtimeMs)
                            pressed = true
                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val primary = event.changes.firstOrNull { it.id == first.id }
                                    if (primary == null || !primary.pressed) break
                                    primary.consume()
                                }
                            } finally {
                                pressed = false
                                onHoldEnd(index)
                            }
                        }
                    },
                shape = RoundedCornerShape(18.dp),
                color = when {
                    locked || persistentRunning -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    hotRunning || pressed -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (showToggle) "HOT" else entity.label, style = if (showToggle) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(entity.value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (persistentRunning) "left active" else if (hotRunning || pressed) "recording" else "tap / hold", style = MaterialTheme.typography.labelSmall)
                }
                }
            }
            }
            Text(
                "Total $total · ${entity.durationIntervalsMs.size} events",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BoardPanel(
    state: MulticounterSessionState,
    nowRealtimeMs: Long,
    onDelta: (Int, Int) -> Unit,
    onToggleTimer: (Int) -> Unit,
    onStartAll: () -> Unit,
    onPauseAll: () -> Unit,
    onResetTimers: () -> Unit,
    onResetValues: () -> Unit,
    onFinish: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "${state.entities.size} ${if (state.entities.size == 1) "entity" else "entities"}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (state.showsTimer && state.staggerMs > 0L) {
            Text("stagger ${state.staggerMs / 1000}s", style = MaterialTheme.typography.labelMedium)
        }
    }

    if (state.showsTimer) {
        Spacer(Modifier.height(8.dp))
        if (state.hasExperimentTimer) {
            Text(
                "Experiment ${MulticounterSessionState.formatDuration(state.experimentRemainingMs(nowRealtimeMs), state.timerPrecision)} remaining" +
                    if (state.experimentRemainingMs(nowRealtimeMs) == 0L) " · complete" else "",
                style = MaterialTheme.typography.labelLarge,
                color = if (state.experimentRemainingMs(nowRealtimeMs) == 0L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onStartAll, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Start all") }
            OutlinedButton(onClick = onPauseAll, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Pause all") }
            OutlinedButton(onClick = onResetTimers, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) { Text("Reset time") }
        }
    }
    if (state.showsCounter) {
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onResetValues, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) { Text("Reset values") }
    }

    Spacer(Modifier.height(8.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.entities.forEachIndexed { index, entity ->
            EntityBoardRow(
                state = state,
                entity = entity,
                index = index,
                nowRealtimeMs = nowRealtimeMs,
                onDelta = onDelta,
                onToggleTimer = onToggleTimer
            )
        }
    }

    if (state.showsCounter && (state.showTotal || state.showLeader)) {
        Spacer(Modifier.height(8.dp))
        val values = state.entities.map { it.value }
        val status = buildList {
            if (state.showTotal) add("Total ${values.sum()}")
            if (state.showLeader) {
                values.maxOrNull()?.let { best ->
                    val leaders = state.entities.filter { it.value == best }.joinToString(" / ") { it.label }
                    add("Leader $leaders ($best)")
                }
            }
        }.joinToString(" · ")
        Text(status, style = MaterialTheme.typography.labelLarge)
    }

    Spacer(Modifier.height(12.dp))
    Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Finish session") }
}

@Composable
private fun EntityBoardRow(
    state: MulticounterSessionState,
    entity: MulticounterEntity,
    index: Int,
    nowRealtimeMs: Long,
    onDelta: (Int, Int) -> Unit,
    onToggleTimer: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        if (state.showsCounter && !state.showsTimer) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(entity.label, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                OutlinedButton(onClick = { onDelta(index, -1) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text("−") }
                Text(entity.value.toString(), modifier = Modifier.width(54.dp), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Button(onClick = { onDelta(index, 1) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text("+") }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(entity.label, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                    val pending = entity.pendingStartRealtimeMs
                    val timer = state.displayTimerMs(entity, nowRealtimeMs)
                    val pendingSuffix = if (pending != null && pending > nowRealtimeMs) {
                        " +${ceil((pending - nowRealtimeMs) / 1000.0).toInt()}s"
                    } else ""
                    Text(
                        MulticounterSessionState.formatDuration(timer, state.timerPrecision) + pendingSuffix,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.width(6.dp))
                    OutlinedButton(
                        onClick = { onToggleTimer(index) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            when {
                                entity.pendingStartRealtimeMs != null -> "Cancel"
                                entity.runningSinceRealtimeMs != null -> "Pause"
                                else -> "Start"
                            }
                        )
                    }
                }
                if (state.showsCounter) {
                    Spacer(Modifier.height(5.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onDelta(index, -1) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 6.dp)) { Text("−") }
                        Text(entity.value.toString(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        Button(onClick = { onDelta(index, 1) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 6.dp)) { Text("+") }
                    }
                    if (state.mode == MulticounterSessionState.MODE_COUNT_AND_DURATION) {
                        val total = MulticounterSessionState.formatDuration(state.currentElapsedMs(entity, nowRealtimeMs), state.timerPrecision)
                        val intervals = entity.durationIntervalsMs.joinToString(", ") {
                            MulticounterSessionState.formatDuration(it, state.timerPrecision)
                        }.ifBlank { "—" }
                        Text(
                            "Total $total · Events $intervals",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactChoice(
    label: String,
    value: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    Text(label, style = MaterialTheme.typography.labelLarge)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (key, title) ->
            if (key == value) {
                Button(onClick = { onSelected(key) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp)) { Text("✓ $title") }
            } else {
                OutlinedButton(onClick = { onSelected(key) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp)) { Text(title) }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onValue: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = value, onCheckedChange = onValue)
    }
}

private fun String.integerText(): String =
    filter { it.isDigit() || it == '-' }.let { filtered ->
        if (filtered.startsWith("-")) "-" + filtered.removePrefix("-").replace("-", "") else filtered.replace("-", "")
    }

