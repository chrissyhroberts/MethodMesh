package com.example.methodmesh.core.timeassurance

import com.example.methodmesh.platform.timestamp.TrustedTimestampEvidence
import java.time.Instant

/**
 * Shared bridge for capabilities that validate RFC 3161 evidence and want to
 * publish it as a clock-assurance anchor. Capability modules may call this
 * core service after their own trust-path validation; core deliberately does
 * not know which capability acquired the evidence.
 */
object TrustedTimestampClockAnchor {
    fun publishIfTrusted(
        evidence: TrustedTimestampEvidence,
        acquisitionStarted: MonotonicSnapshot,
        acquisitionCompleted: MonotonicSnapshot
    ): ClockAnchorPublishResult? {
        if (evidence.trustStatus != TRUSTED_REGISTRY_STATUS) return null

        return runCatching {
            ClockAssuranceRuntime.publishVerifiedAnchor(
                VerifiedTimeAnchorCandidate(
                    trustedTime = Instant.parse(evidence.generationTimeIso),
                    source = "rfc3161:${evidence.authorityUrl}",
                    evidenceHash = evidence.tokenSha256,
                    acquisitionStarted = acquisitionStarted,
                    acquisitionCompleted = acquisitionCompleted,
                    sourcePrecisionMillis = RFC3161_SOURCE_PRECISION_MS
                )
            )
        }.getOrElse { error ->
            ClockAnchorPublishResult(
                accepted = false,
                reason = "Trusted timestamp proof succeeded, but shared clock anchoring failed: " +
                    (error.message ?: error::class.java.simpleName)
            )
        }
    }

    private const val TRUSTED_REGISTRY_STATUS = "trusted_registry_match"
    private const val RFC3161_SOURCE_PRECISION_MS = 1000L
}
