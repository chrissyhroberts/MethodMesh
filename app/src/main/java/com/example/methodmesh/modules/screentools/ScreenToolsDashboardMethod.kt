package com.example.methodmesh.modules.screentools

import com.example.methodmesh.core.methodmesh.ArchitectureId
import com.example.methodmesh.core.methodmesh.ArchitectureRef
import com.example.methodmesh.core.methodmesh.ExecutionRequest
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.core.methodmesh.InvocationContext
import com.example.methodmesh.core.methodmesh.KnowledgeObjectType
import com.example.methodmesh.core.methodmesh.MethodContract
import com.example.methodmesh.core.methodmesh.MethodDescriptor
import com.example.methodmesh.core.methodmesh.MethodObjectType
import com.example.methodmesh.core.methodmesh.Signal
import com.example.methodmesh.core.methodmesh.TransformationStatus
import com.example.methodmesh.core.methodmesh.runtime.As100ExecutionEngine
import com.example.methodmesh.core.methodmesh.runtime.As100Method
import com.example.methodmesh.core.methodmesh.withInvocationContext
import com.example.methodmesh.settings.SettingsState

object ScreenToolsDashboardFields {
    const val STATUS = "screen_tools_dashboard_status"
    const val FRAME_REF = "screen_tools_dashboard_frame_ref"
    const val FRAME_COUNT = "screen_tools_dashboard_frame_count"
    const val SELECTION_COUNT = "screen_tools_dashboard_selection_count"
    const val RETENTION = "screen_tools_dashboard_retention"

    val outputs = listOf(STATUS, FRAME_REF, FRAME_COUNT, SELECTION_COUNT, RETENTION)
}

/** Native control surface for the complete Screen Tools workflow. */
object ScreenToolsDashboardMethod : As100Method {
    const val ID = "screen.dashboard"
    private const val VERSION = "0.1.0"

    override val id = ID
    override val ref = ArchitectureRef(ArchitectureId(ID), "Method", "Screen Tools dashboard")
    override val descriptor = MethodDescriptor(
        id = ArchitectureId(ID),
        methodType = MethodObjectType.SignalInterpreter,
        name = "Screen Tools dashboard",
        version = VERSION,
        description = "Open the native Screen Tools workspace for capture, OCR, selection, extraction, crops, memory, web and app actions.",
        outputs = ScreenToolsDashboardFields.outputs,
        graphOutputs = listOf(ID),
        parameters = mapOf(
            "category" to "Screen Tools",
            "status" to "Development",
            "connectivity" to "Offline",
            "retention" to "volatile_process_memory",
            "native_dashboard" to "true"
        )
    )
    override val contract = MethodContract(
        method = ref,
        requiredContext = emptyList(),
        producedKnowledgeTypes = listOf(KnowledgeObjectType.Observation),
        producedFields = descriptor.outputs,
        producedGraphOutputs = descriptor.graphOutputs
    )

    override fun request(action: String, context: Map<String, String>, signals: List<Signal>, inputs: List<ArchitectureRef>) =
        As100ExecutionEngine.request(action = action, method = ref, context = context, signals = signals, inputs = inputs)

    override fun execute(request: ExecutionRequest, settingsState: SettingsState?, transport: String?): ExecutionResult =
        As100ExecutionEngine.complete(
            request,
            TransformationStatus.Unsupported,
            diagnostics = mapOf("reason" to "The Screen Tools dashboard is a native Android workspace.")
        )

    fun result(request: ExecutionRequest, values: Map<String, String>, invocation: InvocationContext?): ExecutionResult =
        As100ExecutionEngine.complete(
            request,
            if (values[ScreenToolsDashboardFields.STATUS] == "succeeded") TransformationStatus.Succeeded else TransformationStatus.Failed,
            diagnostics = values.filterKeys { it == ScreenToolsDashboardFields.STATUS },
        ).withInvocationContext(invocation)
}
