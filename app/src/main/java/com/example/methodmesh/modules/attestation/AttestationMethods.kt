package com.example.methodmesh.modules.attestation

import com.example.methodmesh.core.methodmesh.ArchitectureId
import com.example.methodmesh.core.methodmesh.ArchitectureRef
import com.example.methodmesh.core.methodmesh.AttestationContract
import com.example.methodmesh.core.methodmesh.ExecutionRequest
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.core.methodmesh.InvocationContext
import com.example.methodmesh.core.methodmesh.KnowledgeObjectType
import com.example.methodmesh.core.methodmesh.MethodContract
import com.example.methodmesh.core.methodmesh.MethodDescriptor
import com.example.methodmesh.core.methodmesh.MethodObjectType
import com.example.methodmesh.core.methodmesh.Observation
import com.example.methodmesh.core.methodmesh.ProvenanceContext
import com.example.methodmesh.core.methodmesh.Signal
import com.example.methodmesh.core.methodmesh.Transformation
import com.example.methodmesh.core.methodmesh.TransformationStatus
import com.example.methodmesh.core.methodmesh.runtime.As100ExecutionEngine
import com.example.methodmesh.core.methodmesh.runtime.As100Method
import com.example.methodmesh.settings.SettingsState

object As100CreateAttestationMethod : As100Method {
    const val ID = AttestationContract.METHOD_ID
    const val VERSION = AttestationContract.METHOD_VERSION
    const val SCHEMA_VERSION = AttestationContract.SCHEMA_VERSION

    override val id: String = ID
    override val ref: ArchitectureRef = ArchitectureRef(ArchitectureId(ID), "Method", "Create signed attestation")
    override val descriptor: MethodDescriptor = MethodDescriptor(
        id = ArchitectureId(ID),
        methodType = MethodObjectType.SignalInterpreter,
        name = "Create signed attestation",
        version = VERSION,
        description = "Create a tamper-evident event attestation signed by the phone's non-exportable private key.",
        outputs = listOf(
            "attestation_schema_version", "attestation_id", "study_id", "event_type",
            "event_payload_hash", "event_payload_mode", "commitment_recipe", "commitment_recipe_sha256",
            "verification_method", "verification_evidence_format", "verification_evidence_hash",
            "device_event_time_iso", "device_monotonic_counter", "previous_attestation_hash",
            "attestation_hash", "hash_algorithm", "public_key_id", "public_key_algorithm",
            "public_key_format", "public_key_base64", "signature", "signature_algorithm",
            "trusted_timestamp_policy", "trusted_timestamp_status", "trusted_timestamp_authority", "trusted_timestamp_time_iso",
            "trusted_timestamp_serial", "trusted_timestamp_attested_hash", "trusted_timestamp_token_sha256",
            "trusted_timestamp_token_base64"
        ),
        graphOutputs = listOf("attestation.signed_event"),
        parameters = mapOf("category" to "Attestation", "status" to "Experimental")
    )
    override val contract: MethodContract = MethodContract(
        method = ref,
        requiredContext = listOf(
            "event_payload_hash",
            "commitment_recipe",
            "verification_method"
        ),
        producedKnowledgeTypes = listOf(KnowledgeObjectType.Observation),
        producedFields = descriptor.outputs,
        producedGraphOutputs = descriptor.graphOutputs
    )

    override fun request(action: String, context: Map<String, String>, signals: List<Signal>, inputs: List<ArchitectureRef>): ExecutionRequest =
        As100ExecutionEngine.request(action = action, method = ref, context = context, signals = signals, inputs = inputs)

    override fun execute(request: ExecutionRequest, settingsState: SettingsState?, transport: String?): ExecutionResult {
        val c = request.context
        val requestedMethodVersion = c["attestation_method_version"]?.trim().orEmpty()
        if (requestedMethodVersion.isNotBlank() && requestedMethodVersion != VERSION) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf("reason" to "attestation.create requested method version $requestedMethodVersion, but this device provides $VERSION")
            )
        }
        val requestedSchemaVersion = c["attestation_schema_version"]?.trim().orEmpty()
        if (requestedSchemaVersion.isNotBlank() && requestedSchemaVersion != SCHEMA_VERSION) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf("reason" to "attestation.create requested schema version $requestedSchemaVersion, but this device provides $SCHEMA_VERSION")
            )
        }
        val method = c["verification_method"]?.takeIf { it.isNotBlank() }?.let { raw ->
            AttestationVerificationMethod.values().firstOrNull { it.name.equals(raw, ignoreCase = true) }
        } ?: return As100ExecutionEngine.complete(
            request = request,
            status = TransformationStatus.Failed,
            diagnostics = mapOf("reason" to "attestation.create requires a valid verification_method")
        )
        val timestampPolicy = try {
            TrustedTimestampPolicy.fromContext(c)
        } catch (error: IllegalArgumentException) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf("reason" to (error.message ?: "Invalid trusted timestamp policy"))
            )
        }
        val resolvedVerification = try {
            if (method == AttestationVerificationMethod.NfcCredential) {
                AttestationEvidenceFactory.nfcCredentialExecution(c)
            } else {
                ResolvedAttestationVerification(
                    evidence = AttestationEvidence(
                        format = c["verification_evidence_format"].orEmpty(),
                        hash = c["verification_evidence_hash"].orEmpty().lowercase()
                    )
                )
            }
        } catch (error: IllegalArgumentException) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf("reason" to (error.message ?: "Invalid verification evidence"))
            )
        }
        val requestedOperatorId = c["operator_id"].orEmpty().trim()
        val operatorId = resolvedVerification.authenticatedOperatorId?.let { authenticatedOperatorId ->
            if (requestedOperatorId.isNotBlank() && requestedOperatorId != authenticatedOperatorId) {
                return As100ExecutionEngine.complete(
                    request = request,
                    status = TransformationStatus.Failed,
                    diagnostics = mapOf(
                        "reason" to "operator_id does not match the authenticated NFC credential subject"
                    )
                )
            }
            authenticatedOperatorId
        } ?: requestedOperatorId
        val trustedTimestampAuthority = c["trusted_timestamp_authority"]
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: c["timestamp_authority"]?.trim()?.takeIf { it.isNotBlank() }
            ?: DEFAULT_TRUSTED_TIMESTAMP_AUTHORITY_URL
        val trustedTimestampTimeoutMs = c["trusted_timestamp_timeout_ms"]
            ?.trim()
            ?.toIntOrNull()
            ?: 3500
        val record = try {
            AttestationRepository.createRecord(
                studyId = c["study_id"].orEmpty(),
                operatorId = operatorId,
                subjectRef = c["subject_ref"].orEmpty().ifBlank { InvocationContext.from(c)?.subjectRef()?.id?.value.orEmpty() },
                eventType = c["event_type"].orEmpty(),
                eventPayloadHash = c["event_payload_hash"],
                commitmentRecipe = c["commitment_recipe"],
                verificationMethod = method,
                verificationEvidence = resolvedVerification.evidence,
                trustedTimestampPolicy = timestampPolicy,
                trustedTimestampAuthorityUrl = trustedTimestampAuthority,
                trustedTimestampTimeoutMs = trustedTimestampTimeoutMs
            )
        } catch (error: TrustedTimestampRequiredException) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf(
                    "reason" to (error.message ?: "Trusted timestamp required but unavailable"),
                    "trusted_timestamp_policy" to timestampPolicy.wireValue,
                    "trusted_timestamp_status" to "required_failed",
                    "trusted_timestamp_authority" to trustedTimestampAuthority
                )
            )
        } catch (error: IllegalArgumentException) {
            return As100ExecutionEngine.complete(
                request = request,
                status = TransformationStatus.Failed,
                diagnostics = mapOf(
                    "reason" to (error.message ?: "Invalid attestation payload input"),
                    "trusted_timestamp_policy" to timestampPolicy.wireValue,
                    "trusted_timestamp_authority" to trustedTimestampAuthority
                )
            )
        }
        val operatorAssertionExtra = buildMap {
            resolvedVerification.operatorAssertionBasis?.let { basis ->
                put("operator_assertion_basis", basis)
            }
            resolvedVerification.operatorAssertionEvidence.forEach { (key, value) ->
                if (value.isNotBlank()) put("operator_assertion_$key", value)
            }
        }
        val provenance = ProvenanceContext(
            provider = "methodmesh.attestation",
            methodId = ID,
            methodVersion = VERSION,
            deviceId = record.publicKeyId,
            operatorId = record.operatorId,
            extra = operatorAssertionExtra
        )
        val observation = Observation(
            phenomenon = "attestation.signed_event",
            subject = InvocationContext.from(c)?.subjectRef(),
            values = record.asOutputMap(),
            temporalContext = request.temporalContext.copy(eventTimeEpochMs = record.deviceEventTimeEpochMs),
            provenance = provenance
        )
        val transformation = Transformation(
            action = "attestation.sign_event",
            method = ref,
            outputs = listOf(ArchitectureRef(observation.id, observation.objectType, observation.phenomenon)),
            status = TransformationStatus.Succeeded,
            temporalContext = observation.temporalContext,
            provenance = provenance,
            diagnostics = mapOf("attestation_hash" to record.attestationHash, "public_key_id" to record.publicKeyId)
        )
        return As100ExecutionEngine.complete(
            request = request,
            status = TransformationStatus.Succeeded,
            observations = listOf(observation),
            transformations = listOf(transformation),
            diagnostics = mapOf("attestation_hash" to record.attestationHash, "public_key_id" to record.publicKeyId)
        )
    }
}

object As100CreateAttestationAnchorMethod : As100Method {
    const val ID = "attestation.anchor_bundle"
    private const val VERSION = "1.0.0"

    override val id: String = ID
    override val ref: ArchitectureRef = ArchitectureRef(ArchitectureId(ID), "Method", "Create nightly attestation anchor")
    override val descriptor: MethodDescriptor = MethodDescriptor(
        id = ArchitectureId(ID),
        methodType = MethodObjectType.Workflow,
        name = "Create nightly attestation anchor",
        version = VERSION,
        description = "Export the current signed attestation-chain head and public key for submission through an ODK nightly anchor form.",
        outputs = listOf(
            "anchor_id", "study_id", "operator_id", "public_key_id", "public_key_base64",
            "last_anchor_hash", "current_chain_head_hash", "number_of_attestations",
            "first_unanchored_attestation_time", "last_unanchored_attestation_time",
            "attestation_record_bundle_hash", "bundle_signature", "created_device_time_iso"
        ),
        graphOutputs = listOf("attestation.odk_anchor_bundle"),
        parameters = mapOf("category" to "Attestation", "status" to "Experimental")
    )
    override val contract: MethodContract = MethodContract(
        method = ref,
        producedKnowledgeTypes = listOf(KnowledgeObjectType.Observation),
        producedFields = descriptor.outputs,
        producedGraphOutputs = descriptor.graphOutputs
    )

    override fun request(action: String, context: Map<String, String>, signals: List<Signal>, inputs: List<ArchitectureRef>): ExecutionRequest =
        As100ExecutionEngine.request(action = action, method = ref, context = context, signals = signals, inputs = inputs)

    override fun execute(request: ExecutionRequest, settingsState: SettingsState?, transport: String?): ExecutionResult {
        val c = request.context
        val bundle = AttestationRepository.createAnchorBundle(
            studyId = c["study_id"].orEmpty().ifBlank { "study_demo" },
            operatorId = c["operator_id"].orEmpty().ifBlank { "operator_unknown" }
        )
        val provenance = ProvenanceContext(
            provider = "methodmesh.attestation",
            methodId = ID,
            methodVersion = VERSION,
            deviceId = bundle.publicKeyId,
            operatorId = bundle.operatorId
        )
        val observation = Observation(
            phenomenon = "attestation.odk_anchor_bundle",
            subject = InvocationContext.from(c)?.subjectRef(),
            values = bundle.asOdkFields(),
            temporalContext = request.temporalContext,
            provenance = provenance
        )
        val transformation = Transformation(
            action = "attestation.create_odk_anchor_bundle",
            method = ref,
            outputs = listOf(ArchitectureRef(observation.id, observation.objectType, observation.phenomenon)),
            status = TransformationStatus.Succeeded,
            temporalContext = observation.temporalContext,
            provenance = provenance,
            diagnostics = mapOf("chain_head" to bundle.currentChainHeadHash, "bundle_hash" to bundle.bundlePayloadHash)
        )
        return As100ExecutionEngine.complete(
            request = request,
            status = TransformationStatus.Succeeded,
            observations = listOf(observation),
            transformations = listOf(transformation),
            diagnostics = mapOf("chain_head" to bundle.currentChainHeadHash, "bundle_hash" to bundle.bundlePayloadHash)
        )
    }
}
