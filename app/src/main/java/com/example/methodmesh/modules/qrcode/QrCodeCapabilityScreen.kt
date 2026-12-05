package com.example.methodmesh.modules.qrcode

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.view.View
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.methodmesh.core.methodmesh.ArchitectureId
import com.example.methodmesh.transport.workflow.ui.CanonicalCommittedResultActions
import com.example.methodmesh.transport.workflow.ui.CapturedExecutionRecovery
import com.example.methodmesh.transport.workflow.ui.rememberRetainedExecutionResult
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.core.methodmesh.TemporalContext
import com.example.methodmesh.core.methodmesh.runtime.As100ExecutionEngine
import com.example.methodmesh.core.methodmesh.runtime.As100Method
import com.example.methodmesh.core.methodmesh.withInvocationContext
import com.example.methodmesh.transport.OutputFormatter
import com.example.methodmesh.transport.workflow.ui.CapabilityCompletionMode
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenContext
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenSpec
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import java.time.Instant

/**
 * Reusable invocation boundary for the barcode capability.
 *
 * Parent capabilities call the returned function instead of embedding QR scanning.
 * The dependency performs camera capture and returns the canonical AS100 result.
 */
@Composable
fun rememberBarcodeCapabilityInvocation(
    context: CapabilityScreenContext,
    sourceLabel: String = "camera_zxing",
    onResult: (ExecutionResult) -> Unit,
    onCancel: () -> Unit,
    onError: (String) -> Unit = {}
): () -> Unit {
    val currentContext by rememberUpdatedState(context)
    val currentSourceLabel by rememberUpdatedState(sourceLabel)
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnCancel by rememberUpdatedState(onCancel)
    val currentOnError by rememberUpdatedState(onError)

    val launcher = rememberLauncherForActivityResult(ScanContract()) { scan ->
        val payload = scan.contents
        if (payload.isNullOrEmpty()) {
            currentOnCancel()
        } else {
            val execution = runCatching {
                buildBarcodeScanResult(
                    context = currentContext,
                    payload = payload,
                    sourceLabel = currentSourceLabel,
                    formatName = scan.formatName.orEmpty().ifBlank { "UNKNOWN" },
                    scanTimeIso = Instant.now().toString()
                )
            }.getOrElse { error ->
                currentOnError(error.message ?: "Barcode capture failed.")
                return@rememberLauncherForActivityResult
            }
            currentOnResult(execution)
        }
    }

    return {
        launcher.launch(
            ScanOptions().apply {
                val requestedFormats = barcodeFormats(currentContext.action.settings["barcode_formats"])
                // ZXing represents all supported formats by leaving this unset.
                if (requestedFormats != null) setDesiredBarcodeFormats(requestedFormats)
                setPrompt("Point the camera at a QR, Data Matrix, or barcode")
                setBeepEnabled(false)
                // Do not pin the ZXing capture activity to portrait. Dependency
                // launches should follow the device so the viewfinder line stays
                // horizontal in both portrait and landscape.
                setOrientationLocked(false)
                setBarcodeImageEnabled(false)
            }
        )
    }
}

internal fun barcodeFormats(raw: String?): Collection<String>? = raw
    ?.split(Regex("[|,;\\s]+"))
    ?.map { it.trim().uppercase() }
    ?.filter(String::isNotBlank)
    ?.distinct()
    ?.takeIf(List<String>::isNotEmpty)

/**
 * Production barcode instrument aligned to the current native-run lifecycle.
 *
 * Capture produces a mutable working result. Commit freezes that result. Native
 * runs then expose beef-first share/save/copy actions on the same screen; ODK,
 * protocol and schedule origins return the frozen canonical payload immediately
 * to their caller when Commit is pressed.
 */
private class CodeScanCapabilityScreen(
    override val capabilityId: String,
    override val title: String,
    override val description: String
) : CapabilityScreenSpec {

    @Composable
    override fun Render(
        context: CapabilityScreenContext,
        onBack: () -> Unit,
        onConfirmed: (ExecutionResult) -> Unit,
        onCancel: () -> Unit
    ) {
        val appContext = LocalContext.current
        val automaticReturn = context.completionMode == CapabilityCompletionMode.AutomaticReturn
        val formatSettingVisible = context.settingShouldBeShown("barcode_formats")

        var barcodeFormatsValue by rememberSaveable(context.action.canonicalId) {
            mutableStateOf(context.action.settings["barcode_formats"] ?: context.action.settings["input_barcode_formats"] ?: "")
        }
        var status by rememberSaveable(context.action.canonicalId) {
            mutableStateOf("Scanning…")
        }

        // Working result state. The embedded camera stays live while this result
        // changes; only a deliberate Commit freezes the execution payload.
        var workingPayload by rememberSaveable(context.action.canonicalId) { mutableStateOf<String?>(null) }
        var workingFormat by rememberSaveable(context.action.canonicalId) { mutableStateOf("UNKNOWN") }
        var workingSource by rememberSaveable(context.action.canonicalId) { mutableStateOf("camera_zxing") }
        var workingScanTime by rememberSaveable(context.action.canonicalId) { mutableStateOf<String?>(null) }
        var workingResult by rememberRetainedExecutionResult("barcode-scan-working:${context.action.canonicalId}")
        var committedResult by rememberRetainedExecutionResult("barcode-scan-committed:${context.action.canonicalId}")
        var hadCommitted by rememberSaveable(context.action.canonicalId) { mutableStateOf(false) }

        var actionsBusy by remember { mutableStateOf(false) }
        var showTechnicalDetails by rememberSaveable(context.action.canonicalId) { mutableStateOf(false) }
        var showFormatOptions by rememberSaveable(context.action.canonicalId) { mutableStateOf(false) }

        val scannerContext = context.copy(
            action = context.action.copy(
                settings = context.action.settings + mapOf("barcode_formats" to barcodeFormatsValue)
            )
        )

        LaunchedEffect(barcodeFormatsValue) {
            context.onSettingsChanged(mapOf("barcode_formats" to barcodeFormatsValue))
        }

        fun clearWorkingForNewScan() {
            workingPayload = null
            workingFormat = "UNKNOWN"
            workingSource = "camera_zxing"
            workingScanTime = null
            workingResult = null
        }

        fun clearCommitForEdit() {
            committedResult = null
            hadCommitted = false
            actionsBusy = false
        }

        fun acceptDecodedPayload(payload: String, formatName: String) {
            if (payload.isBlank()) return
            val normalizedFormat = formatName.ifBlank { "UNKNOWN" }
            // Continuous decoding reports the same stationary code repeatedly.
            // Keep the current result stable until a genuinely different code
            // or format is observed.
            if (payload == workingPayload && normalizedFormat == workingFormat) return
            val captured = runCatching {
                buildBarcodeScanResult(
                    context = scannerContext,
                    payload = payload,
                    sourceLabel = "camera_zxing",
                    formatName = normalizedFormat,
                    scanTimeIso = Instant.now().toString()
                )
            }.getOrElse { error ->
                status = error.message ?: "Barcode capture failed."
                return
            }
            val fields = captured.observations.firstOrNull()?.values.orEmpty()
            workingPayload = fields["barcode_payload"]
            workingFormat = fields["barcode_format"].orEmpty().ifBlank { "UNKNOWN" }
            workingSource = fields["barcode_source"].orEmpty().ifBlank { "camera_zxing" }
            workingScanTime = fields["barcode_scan_time_iso"].orEmpty().ifBlank { Instant.now().toString() }
            workingResult = captured
            status = "Latest code detected."
        }

        fun commitWorkingResult() {
            val result = workingResult ?: return
            committedResult = result
            hadCommitted = true
            status = "Committed."
            if (automaticReturn) onConfirmed(result)
        }

        if ((hadCommitted && committedResult == null) || (!hadCommitted && workingPayload != null && workingResult == null)) {
            CapturedExecutionRecovery(onRestart = {
                clearCommitForEdit(); clearWorkingForNewScan(); showFormatOptions = false
                status = "Scanning…"
            }, onClose = onCancel, restartLabel = "Start new scan")
            return
        }

        val workingFields = workingResult?.observations?.firstOrNull()?.values.orEmpty()
        val workingUrl = workingFields["barcode_payload_url"]?.takeIf(String::isNotBlank)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScannerHeader(
                committed = committedResult != null && !automaticReturn
            )

            if (committedResult != null && !automaticReturn) {
                BarcodeScanCommittedResult(
                    context = context,
                    result = requireNotNull(committedResult),
                    showTechnicalDetails = showTechnicalDetails,
                    onToggleTechnicalDetails = { showTechnicalDetails = !showTechnicalDetails },
                    onCopy = { value, label -> copyValue(appContext, value, label) },
                    onOpenLink = { url -> openHttpLink(appContext, url) },
                    onConfirmed = onConfirmed,
                    onBusyChanged = { actionsBusy = it },
                    onNewScan = {
                        if (!actionsBusy) {
                            clearCommitForEdit()
                            clearWorkingForNewScan()
                            showFormatOptions = false
                            status = "Scanning…"
                        }
                    }
                )
            } else {
                BarcodePresetAuthoring(
                    context = context,
                    methodId = As100BarcodeScanMethod.ID,
                    methodName = "Barcode scanner",
                    currentSettings = mapOf("barcode_formats" to barcodeFormatsValue)
                )

                EmbeddedBarcodeScannerWindow(
                    formatsRaw = barcodeFormatsValue,
                    active = committedResult == null,
                    payload = workingPayload,
                    formatName = workingFormat,
                    payloadUrl = workingUrl,
                    status = status,
                    onDecoded = ::acceptDecodedPayload,
                    onStatus = { status = it },
                    onCopyPayload = { payload -> copyValue(appContext, payload, "Barcode payload") },
                    onOpenLink = { url -> openHttpLink(appContext, url) },
                    onCommit = { commitWorkingResult() }
                )

                if (formatSettingVisible) {
                    CompactFormatChooser(
                        selectedValue = barcodeFormatsValue,
                        expanded = showFormatOptions,
                        onToggle = { showFormatOptions = !showFormatOptions },
                        onSelected = { selected ->
                            if (selected != barcodeFormatsValue) {
                                barcodeFormatsValue = selected
                                clearWorkingForNewScan()
                                status = "Format filter changed. Scanning…"
                            }
                            showFormatOptions = false
                        }
                    )
                }

                if (workingResult != null) {
                    Text(
                        "The scanner remains live until Commit. A different code replaces this working result.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (context.stepNumber > 1) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                    }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                }
            }
        }
    }
}

@Composable
private fun ScannerHeader(
    committed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Scan code", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "QR, Data Matrix, Aztec, PDF417 and common barcodes",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (committed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                if (committed) "COMMITTED" else "LIVE",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (committed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmbeddedBarcodeScannerWindow(
    formatsRaw: String,
    active: Boolean,
    payload: String?,
    formatName: String,
    payloadUrl: String?,
    status: String,
    onDecoded: (String, String) -> Unit,
    onStatus: (String) -> Unit,
    onCopyPayload: (String) -> Unit,
    onOpenLink: (String) -> Unit,
    onCommit: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val lifecycleOwner = remember(context) { context.findLifecycleOwner() }
    var cameraGranted by rememberSaveable {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraGranted = granted
    }
    val onDecodedState = rememberUpdatedState(onDecoded)
    val onStatusState = rememberUpdatedState(onStatus)
    val formatsState = rememberUpdatedState(formatsRaw)
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        onStatusState.value("Reading saved image…")
        decodeBarcodeImage(
            context = context,
            uri = uri,
            formatsRaw = formatsState.value,
            onDecoded = onDecodedState.value,
            onStatus = onStatusState.value
        )
    }

    LaunchedEffect(Unit) {
        if (!cameraGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 16f / 7f else 4f / 3f),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 2.dp
    ) {
        Box(Modifier.fillMaxSize()) {
            if (!cameraGranted) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Camera access is needed", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "MethodMesh scans locally on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Allow camera")
                    }
                }
            } else {
                val onDecodedState = rememberUpdatedState(onDecoded)
                val callback = remember {
                    object : BarcodeCallback {
                        override fun barcodeResult(result: BarcodeResult) {
                            val decoded = result.text.orEmpty()
                            if (decoded.isNotBlank()) {
                                onDecodedState.value(decoded, result.barcodeFormat?.name.orEmpty().ifBlank { "UNKNOWN" })
                            }
                        }
                    }
                }
                var scannerView by remember { mutableStateOf<DecoratedBarcodeView?>(null) }
                val decoderFactory = remember(formatsRaw) { decoderFactoryFor(formatsRaw) }

                AndroidView(
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)),
                    factory = { viewContext ->
                        DecoratedBarcodeView(viewContext).apply {
                            setStatusText("")
                            statusView?.visibility = View.GONE
                            setDecoderFactory(decoderFactory)
                            decodeContinuous(callback)
                            tag = formatsRaw
                            scannerView = this
                            if (active) resume()
                        }
                    },
                    update = { view ->
                        if (view.tag != formatsRaw) {
                            view.pause()
                            view.setDecoderFactory(decoderFactory)
                            view.decodeContinuous(callback)
                            view.tag = formatsRaw
                        }
                        if (active) view.resume() else view.pause()
                    }
                )

                DisposableEffect(lifecycleOwner, scannerView, active) {
                    val view = scannerView
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> if (active) view?.resume()
                            Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> view?.pause()
                            else -> Unit
                        }
                    }
                    lifecycleOwner?.lifecycle?.addObserver(observer)
                    onDispose {
                        lifecycleOwner?.lifecycle?.removeObserver(observer)
                        view?.pause()
                    }
                }
            }

            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
            ) {
                Text(
                    if (active && cameraGranted) "SCANNING" else "CAMERA",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
            ) {
                Text(
                    codeFormatLabel(formatsRaw),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 6.dp
            ) {
                Column(Modifier.fillMaxWidth()) {
                    if (payload.isNullOrBlank()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text("Point the camera at a code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (cameraGranted) status else "Grant camera access to begin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    } else {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CURRENT RESULT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(formatName.ifBlank { "UNKNOWN" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            payload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCopyPayload(payload) },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Tap result to copy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {                            payloadUrl?.let { url ->
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenLink(url) }
                                ) { Text("Open link") }
                            }
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = onCommit
                            ) { Text("Commit") }
                        }
                    }
                    }
                    OutlinedButton(
                        onClick = { imagePicker.launch(arrayOf("image/*")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) { Text("Select from file") }
                }
            }
        }
    }
}

private fun decodeBarcodeImage(
    context: Context,
    uri: Uri,
    formatsRaw: String,
    onDecoded: (String, String) -> Unit,
    onStatus: (String) -> Unit
) {
    val requestedFormats = mlKitBarcodeFormats(formatsRaw)
    val options = BarcodeScannerOptions.Builder().apply {
        if (requestedFormats != null) setBarcodeFormats(requestedFormats.first(), *requestedFormats.drop(1).toIntArray())
    }.build()
    val scanner = BarcodeScanning.getClient(options)
    val task = runCatching { scanner.process(InputImage.fromFilePath(context, uri)) }
        .getOrElse { error ->
            scanner.close()
            onStatus("Could not open image: ${error.message ?: "unknown error"}")
            return
        }
    task.addOnSuccessListener { results ->
        val decoded = results.firstOrNull { !it.rawValue.isNullOrBlank() }
        if (decoded == null) {
            onStatus("No barcode found in that image.")
        } else {
            onDecoded(decoded.rawValue.orEmpty(), mlKitBarcodeFormatName(decoded.format))
            onStatus("Saved image decoded.")
        }
    }.addOnFailureListener { error ->
        onStatus("Could not read image: ${error.message ?: "unknown error"}")
    }.addOnCompleteListener {
        scanner.close()
    }
}

private fun mlKitBarcodeFormats(raw: String): IntArray? {
    val formats = barcodeFormats(raw)?.mapNotNull { name ->
        when (name) {
            "QR_CODE" -> Barcode.FORMAT_QR_CODE
            "DATA_MATRIX" -> Barcode.FORMAT_DATA_MATRIX
            "AZTEC" -> Barcode.FORMAT_AZTEC
            "PDF_417", "PDF417" -> Barcode.FORMAT_PDF417
            "CODE_128" -> Barcode.FORMAT_CODE_128
            "CODE_39" -> Barcode.FORMAT_CODE_39
            "CODE_93" -> Barcode.FORMAT_CODE_93
            "CODABAR" -> Barcode.FORMAT_CODABAR
            "EAN_13" -> Barcode.FORMAT_EAN_13
            "EAN_8" -> Barcode.FORMAT_EAN_8
            "ITF" -> Barcode.FORMAT_ITF
            "UPC_A" -> Barcode.FORMAT_UPC_A
            "UPC_E" -> Barcode.FORMAT_UPC_E
            else -> null
        }
    }?.distinct()
    return formats?.takeIf { it.isNotEmpty() }?.toIntArray()
}

private fun mlKitBarcodeFormatName(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR_CODE"
    Barcode.FORMAT_DATA_MATRIX -> "DATA_MATRIX"
    Barcode.FORMAT_AZTEC -> "AZTEC"
    Barcode.FORMAT_PDF417 -> "PDF_417"
    Barcode.FORMAT_CODE_128 -> "CODE_128"
    Barcode.FORMAT_CODE_39 -> "CODE_39"
    Barcode.FORMAT_CODE_93 -> "CODE_93"
    Barcode.FORMAT_CODABAR -> "CODABAR"
    Barcode.FORMAT_EAN_13 -> "EAN_13"
    Barcode.FORMAT_EAN_8 -> "EAN_8"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_UPC_A -> "UPC_A"
    Barcode.FORMAT_UPC_E -> "UPC_E"
    else -> "UNKNOWN"
}

private fun decoderFactoryFor(raw: String): DefaultDecoderFactory {
    val requested = barcodeFormats(raw)
        ?.mapNotNull { name -> runCatching { BarcodeFormat.valueOf(name) }.getOrNull() }
        ?.takeIf { it.isNotEmpty() }
    return if (requested == null) DefaultDecoderFactory() else DefaultDecoderFactory(requested)
}

private fun Context.findLifecycleOwner(): LifecycleOwner? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is LifecycleOwner) return current
        current = current.baseContext
    }
    return current as? LifecycleOwner
}

@Composable
internal fun BarcodeScanCommittedResult(
    context: CapabilityScreenContext,
    result: ExecutionResult,
    showTechnicalDetails: Boolean,
    onToggleTechnicalDetails: () -> Unit,
    onCopy: (String, String) -> Unit,
    onOpenLink: (String) -> Unit,
    onConfirmed: (ExecutionResult) -> Unit,
    onNewScan: () -> Unit,
    onBusyChanged: (Boolean) -> Unit = {}
) {
    val fields = remember(result) { OutputFormatter.fields(result, includeProvenance = false) }
    var busy by remember(result.request.id.value) { mutableStateOf(false) }
    val payload = fields["barcode_payload"]?.toString().orEmpty()
    val format = fields["barcode_format"]?.toString().orEmpty().ifBlank { "UNKNOWN" }
    val url = fields["barcode_payload_url"]?.toString()?.takeIf(String::isNotBlank)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Committed result", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Frozen for this execution", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        format,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            TappableResultValue("Payload", payload, prominent = true, onCopy = onCopy)

            url?.let {
                Button(modifier = Modifier.fillMaxWidth(), onClick = { onOpenLink(it) }) {
                    Text("Open link")
                }
            }

            CanonicalCommittedResultActions(
                result = result, label = "Barcode scan", screenContext = context,
                primaryText = payload, attachments = emptyList(),
                onDone = { onConfirmed(result) },
                onBusyChanged = { busy = it; onBusyChanged(it) }
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.padding(14.dp)) {
                    TextButton(onClick = onToggleTechnicalDetails) {
                        Text(if (showTechnicalDetails) "Hide technical details" else "Technical details")
                    }
                    if (showTechnicalDetails) {
                        listOf(
                            "Payload kind" to "barcode_payload_kind",
                            "URL" to "barcode_payload_url",
                            "SHA-256" to "barcode_payload_sha256",
                            "Evidence format" to BarcodeEvidenceFields.FORMAT_FIELD,
                            "Evidence hash" to BarcodeEvidenceFields.HASH_FIELD,
                            "Scan time" to "barcode_scan_time_iso",
                            "Source" to "barcode_source"
                        ).forEach { (label, key) ->
                            fields[key]?.toString()?.takeIf(String::isNotBlank)?.let { value ->
                                Spacer(Modifier.height(8.dp))
                                TappableResultValue(label, value, onCopy = onCopy)
                            }
                        }
                    }
                }
            }

            OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !busy, onClick = { if (!busy) onNewScan() }) { Text("New scan") }
        }
    }
}

@Composable
private fun TappableResultValue(
    label: String,
    value: String,
    prominent: Boolean = false,
    onCopy: (String, String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = value.isNotBlank()) { onCopy(value, label) },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (value.isNotBlank()) Text("TAP TO COPY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                value.ifBlank { "—" },
                style = if (prominent) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
                fontWeight = if (prominent) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = if (prominent) 6 else 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactFormatChooser(
    selectedValue: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelected: (String) -> Unit
) {
    val selected = CodeFormatPreset.options.firstOrNull { it.value == selectedValue }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Code formats", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(selected?.label ?: "Custom selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        selected?.description ?: "Format set supplied by the caller.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = onToggle) { Text(if (expanded) "Close" else "Change") }
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                CodeFormatPreset.options.forEach { preset ->
                    val isSelected = preset.value == selectedValue
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onSelected(preset.value) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(preset.label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                                Text(preset.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSelected) Text("SELECTED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
        }    }
}

private fun codeFormatLabel(value: String): String =
    CodeFormatPreset.options.firstOrNull { it.value == value }?.label ?: "Custom formats"

private fun copyValue(context: Context, value: String, label: String) {
    if (value.isBlank()) return
    context.getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

private fun openHttpLink(context: Context, url: String) {
    val safe = BarcodePayloadSemantics.safeHttpUrl(url) ?: return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
    }.onFailure {
        Toast.makeText(context, "No app can open this link.", Toast.LENGTH_SHORT).show()
    }
}

private fun buildBarcodeScanResult(
    context: CapabilityScreenContext,
    payload: String,
    sourceLabel: String,
    formatName: String,
    scanTimeIso: String,
    executionId: String? = null,
    observationId: String? = null,
    transformationId: String? = null,
    relationshipIds: String? = null,
    systemTimeEpochMs: Long? = null
): ExecutionResult {
    val invocationContext = context.request.invocationContext
    val method: As100Method = As100BarcodeScanMethod
    val methodContext = invocationContext.asMap(method.id) +
        context.action.settings + mapOf(
            "barcode_payload" to payload,
            "barcode_source" to sourceLabel,
            "barcode_format" to formatName.ifBlank { "UNKNOWN" },
            "barcode_scan_time_iso" to scanTimeIso
        )

    val canRestoreIdentity = !executionId.isNullOrBlank() &&
        !observationId.isNullOrBlank() &&
        !transformationId.isNullOrBlank() &&
        systemTimeEpochMs != null

    val result = if (canRestoreIdentity) {
        val request = As100ExecutionEngine.request(
            action = method.id,
            method = method.ref,
            id = ArchitectureId(executionId!!),
            context = methodContext,
            temporalContext = TemporalContext(systemTimeEpochMs = systemTimeEpochMs!!)
        )
        As100BarcodeScanMethod.executeWithIdentity(
            request = request,
            observationId = ArchitectureId(observationId!!),
            transformationId = ArchitectureId(transformationId!!)
        )
    } else {
        method.execute(
            request = method.request(action = method.id, context = methodContext),
            settingsState = null,
            transport = context.request.source
        )
    }
    val contextual = result.withInvocationContext(invocationContext)
    val savedRelationshipIds = relationshipIds.orEmpty()
        .split('|')
        .filter { it.isNotBlank() }
    return if (savedRelationshipIds.size == contextual.relationships.size) {
        contextual.copy(
            relationships = contextual.relationships.mapIndexed { index, relationship ->
                relationship.copy(id = ArchitectureId(savedRelationshipIds[index]))
            }
        )
    } else {
        contextual
    }
}

val BarcodeScanCapabilityScreen: CapabilityScreenSpec = CodeScanCapabilityScreen(
    capabilityId = As100BarcodeScanMethod.ID,
    title = "Scan code",
    description = "Automatically detect QR, Data Matrix, Aztec, PDF417, and common 1D barcode formats."
)

private data class CodeFormatPreset(
    val label: String,
    val value: String,
    val description: String
) {
    companion object {
        val options = listOf(
            CodeFormatPreset("Automatic detection", "", "Accept every code format supported by the scanner."),
            CodeFormatPreset("QR codes only", "QR_CODE", "Use when the expected token is definitely a QR code."),
            CodeFormatPreset("Data Matrix only", "DATA_MATRIX", "Useful for medication packs, laboratory labels and compact 2D identifiers."),
            CodeFormatPreset("QR + Data Matrix", "QR_CODE|DATA_MATRIX", "Accept either common square 2D code format."),
            CodeFormatPreset("All 2D codes", "QR_CODE|DATA_MATRIX|PDF_417|AZTEC", "Accept QR, Data Matrix, PDF417 and Aztec."),
            CodeFormatPreset("1D barcodes", "CODE_128|CODE_39|EAN_13|EAN_8|UPC_A|UPC_E", "Accept common linear barcode formats."),
            CodeFormatPreset("Data Matrix + Code 128", "DATA_MATRIX|CODE_128", "Useful for mixed clinical and laboratory label workflows.")
        )
    }
}
