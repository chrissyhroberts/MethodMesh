package com.example.methodmesh.modules.screentools

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.transport.android.IntentRouterActivity
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenContext

private data class ScreenToolAction(
    val title: String,
    val description: String,
    val methodId: String,
    val enabled: (ScreenToolsDashboardState) -> Boolean = { true }
)

private data class ScreenToolsDashboardState(
    val hasFrame: Boolean,
    val selectionCount: Int
)

private val screenToolActions = listOf(
    ScreenToolAction(
        title = "Capture a screen",
        description = "Request screen-sharing permission and collect a volatile frame.",
        methodId = ScreenCaptureMethod.ID
    ),
    ScreenToolAction(
        title = "Read text (OCR)",
        description = "Recognise visible text and word regions from the active frame.",
        methodId = ScreenOcrMethod.ID,
        enabled = { it.hasFrame }
    ),
    ScreenToolAction(
        title = "Select regions",
        description = "Draw and name areas that can be reused for extraction.",
        methodId = ScreenVisualSelectMethod.ID,
        enabled = { it.hasFrame }
    ),
    ScreenToolAction(
        title = "Extract named values",
        description = "Resolve the saved regions against the active frame and review them.",
        methodId = ScreenExtractMethod.ID,
        enabled = { it.hasFrame && it.selectionCount > 0 }
    ),
    ScreenToolAction(
        title = "Create a crop",
        description = "Make a volatile crop for closer inspection or a downstream step.",
        methodId = ScreenCropMethod.ID,
        enabled = { it.hasFrame }
    ),
    ScreenToolAction(
        title = "Save selection memory",
        description = "Encrypt and version the named regions without storing pixels or OCR text.",
        methodId = ScreenMemoryMethod.ID,
        enabled = { it.selectionCount > 0 }
    ),
    ScreenToolAction(
        title = "Capture a webpage",
        description = "Load an HTTPS page and capture its visible WebView viewport.",
        methodId = ScreenWebCaptureMethod.ID
    ),
    ScreenToolAction(
        title = "Open an application",
        description = "Dispatch an installed app package or HTTPS deep link.",
        methodId = ScreenAppOpenMethod.ID
    )
)

@Composable
fun ScreenToolsDashboard(
    context: CapabilityScreenContext,
    onBack: () -> Unit,
    onCancel: () -> Unit
) {
    val androidContext = LocalContext.current
    var status by remember { mutableStateOf("Choose a tool to begin.") }
    val state = ScreenToolsDashboardState(
        hasFrame = ScreenToolsSession.active() != null,
        selectionCount = ScreenToolsSession.selections.size
    )

    fun openTool(action: ScreenToolAction) {
        if (!action.enabled(state)) return
        androidContext.startActivity(screenToolIntent(androidContext, action.methodId))
        status = "Opened ${action.title.lowercase()}. Return here to continue the workflow."
    }

    val activeFrame = ScreenToolsSession.active()
    val completedSteps = listOf(
        state.hasFrame,
        state.hasFrame && ScreenToolsSession.failure.isBlank(),
        state.selectionCount > 0
    ).count { it }

    Column(Modifier.fillMaxWidth()) {
        Text(
            "One workspace for capture, reading and reuse",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "All screen frames, OCR results and crops stay volatile. Selection Memory stores only encrypted region definitions.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Current session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        activeFrame != null -> "Active frame ${activeFrame.bitmap.width} × ${activeFrame.bitmap.height} · ${ScreenToolsSession.frames.size} retained"
                        else -> "No captured frame yet"
                    }
                )
                Text("${state.selectionCount} named region(s) · $completedSteps of 3 core steps ready", style = MaterialTheme.typography.bodySmall)
                if (activeFrame != null) {
                    Spacer(Modifier.height(10.dp))
                    Image(
                        bitmap = activeFrame.bitmap.asImageBitmap(),
                        contentDescription = "Active captured screen",
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { openTool(screenToolActions.first()) }) {
                        Text(if (activeFrame == null) "Capture screen" else "Capture another")
                    }
                    OutlinedButton(onClick = {
                        ScreenToolsSession.clear()
                        status = "Session cleared. Capture a new screen to begin."
                    }) { Text("Clear session") }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Workflow tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(screenToolActions.drop(1), key = { it.methodId }) { action ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(action.title, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(3.dp))
                            Text(action.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { openTool(action) },
                            enabled = action.enabled(state)
                        ) { Text("Open") }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Text(status, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            OutlinedButton(onClick = onCancel) { Text("Close") }
        }
    }
}

private fun screenToolIntent(context: Context, methodId: String): Intent =
    Intent(context, IntentRouterActivity::class.java).apply {
        action = "com.example.methodmesh.EXECUTE_METHOD(" +
            "method_id='$methodId',source='screen_tools_dashboard_tool',caller='screen_tools_dashboard'" +
            ")"
    }
