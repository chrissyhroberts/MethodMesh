package com.example.methodmesh.modules.screentools

import androidx.compose.runtime.Composable
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenContext
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenSpec

object ScreenToolsDashboardCapabilityScreen : CapabilityScreenSpec {
    override val capabilityId = ScreenToolsDashboardMethod.ID
    override val title = "Screen Tools dashboard"
    override val description = "One workspace for capture, OCR, selection, extraction, crops, memory, web and app actions."

    @Composable
    override fun Render(
        context: CapabilityScreenContext,
        onBack: () -> Unit,
        onConfirmed: (ExecutionResult) -> Unit,
        onCancel: () -> Unit
    ) {
        ScreenToolsDashboard(context = context, onBack = onBack, onCancel = onCancel)
    }
}
