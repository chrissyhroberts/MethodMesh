package com.example.methodmesh.core.timeassurance

import com.example.methodmesh.platform.timestamp.TrustedTimestampEngine
import com.example.methodmesh.platform.timestamp.TrustedTimestampEvidence

data class TimestampSubject(
    val displayName: String,
    val sizeBytes: Long,
    val sha256: String
)

/**
 * Shared RFC 3161 timestamping service for capability outputs.
 *
 * Callers provide the exact SHA-256 subject they want timestamped. The service
 * performs the network request, validates the response against the configured
 * authority, creates the portable proof bundle, and may publish accepted
 * evidence into Clock Assurance. It does not decide what the capability's
 * result means or attest any domain claim.
 */
object TrustedTimestampService {
    data class Request(
        val source: TimestampSubject,
        val sha256: ByteArray,
        val authorityUrl: String,
        val timeoutMs: Int = 10_000,
        val publishClockAnchor: Boolean = true
    )

    data class Result(
        val evidence: TrustedTimestampEvidence,
        val proofBytes: ByteArray,
        val clockAnchor: ClockAnchorPublishResult?
    )

    fun timestamp(request: Request): Result {
        require(request.sha256.size == 32) { "Timestamp subject must be a SHA-256 digest." }
        val started = ClockAssuranceRuntime.monotonicSnapshot()
        val (timestampRequest, responseDer) = TrustedTimestampEngine.requestTimestamp(
            digest = request.sha256,
            authorityUrl = request.authorityUrl,
            timeoutMs = request.timeoutMs
        )
        val evidence = TrustedTimestampEngine.parseAndValidate(
            request = timestampRequest,
            responseDer = responseDer,
            digest = request.sha256,
            authorityUrl = request.authorityUrl,
            timeoutMs = request.timeoutMs
        )
        val completed = ClockAssuranceRuntime.monotonicSnapshot()
        val anchor = if (request.publishClockAnchor) {
            TrustedTimestampClockAnchor.publishIfTrusted(evidence, started, completed)
        } else {
            null
        }
        return Result(
            evidence = evidence,
            proofBytes = TrustedTimestampEngine.createProofZip(
                com.example.methodmesh.platform.timestamp.TimestampSource(
                    displayName = request.source.displayName,
                    sizeBytes = request.source.sizeBytes,
                    sha256 = request.source.sha256
                ),
                evidence
            ),
            clockAnchor = anchor
        )
    }
}
