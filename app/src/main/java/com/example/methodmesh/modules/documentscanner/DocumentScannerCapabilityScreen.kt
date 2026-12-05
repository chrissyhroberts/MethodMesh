package com.example.methodmesh.modules.documentscanner

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.methodmesh.core.methodmesh.ExecutionResult
import com.example.methodmesh.transport.OutputFormatter
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenContext
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenScaffold
import com.example.methodmesh.transport.workflow.ui.CapabilityScreenSpec
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.example.methodmesh.platform.timestamp.TimestampSource
import com.example.methodmesh.platform.timestamp.TrustedTimestampAuthorities
import com.example.methodmesh.platform.timestamp.TrustedTimestampEngine
import com.example.methodmesh.platform.timestamp.toHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import kotlin.math.min

object DocumentScannerCapabilityScreen : CapabilityScreenSpec {
    override val capabilityId = As100DocumentScannerMethod.ID
    override val title = "Document scanner"
    override val description = "Scan paper pages and return PDF/OCR attachments."

    @Composable
    override fun Render(
        context: CapabilityScreenContext,
        onBack: () -> Unit,
        onConfirmed: (ExecutionResult) -> Unit,
        onCancel: () -> Unit
    ) {
        val appContext = LocalContext.current
        val scope = rememberCoroutineScope()
        var pageLimitText by rememberSaveable { mutableStateOf(context.action.settings["page_limit"] ?: context.action.settings["input_page_limit"] ?: "10") }
        var scannerMode by rememberSaveable { mutableStateOf(context.action.settings["scanner_mode"] ?: context.action.settings["input_scanner_mode"] ?: "full") }
        var allowGallery by rememberSaveable { mutableStateOf((context.action.settings["allow_gallery_import"] ?: context.action.settings["input_allow_gallery_import"] ?: "true").equals("true", true)) }
        var runOcr by rememberSaveable { mutableStateOf((context.action.settings["run_ocr"] ?: context.action.settings["input_run_ocr"] ?: "true").equals("true", true)) }
        var returnSearchablePdf by rememberSaveable { mutableStateOf((context.action.settings["return_searchable_pdf"] ?: context.action.settings["input_return_searchable_pdf"] ?: "true").equals("true", true)) }
        var returnTextFile by rememberSaveable { mutableStateOf((context.action.settings["return_text_file"] ?: context.action.settings["input_return_text_file"] ?: "true").equals("true", true)) }
        var timestampPolicy by rememberSaveable { mutableStateOf(context.action.settings["timestamp_policy"] ?: context.action.settings["input_timestamp_policy"] ?: "disabled") }
        var status by rememberSaveable { mutableStateOf("Ready to scan a paper document.") }
        var launched by rememberSaveable(context.action.canonicalId) { mutableStateOf(false) }
        var resultFieldsJson by rememberSaveable(context.action.canonicalId) { mutableStateOf<String?>(null) }
        val runtimeSettingsVisible = listOf(
            "page_limit",
            "scanner_mode",
            "allow_gallery_import",
            "run_ocr",
            "return_searchable_pdf",
            "return_text_file",
            "timestamp_policy"
        ).any(context::settingIsRuntimeInput)
        val resultValues = remember(resultFieldsJson) { resultFieldsJson?.let(::documentScannerValuesFromJson) }
        val result = remember(resultValues, context.request.invocationContext) {
            resultValues?.let { values ->
                val request = As100DocumentScannerMethod.request(
                    action = As100DocumentScannerMethod.ID,
                    context = context.request.invocationContext.asMap(As100DocumentScannerMethod.ID) + context.action.settings,
                    signals = emptyList(),
                    inputs = emptyList()
                )
                As100DocumentScannerMethod.result(request, values, context.request.invocationContext)
            }
        }

        LaunchedEffect(pageLimitText, scannerMode, allowGallery, runOcr, returnSearchablePdf, returnTextFile, timestampPolicy) {
            context.onSettingsChanged(
                mapOf(
                    "page_limit" to pageLimitText,
                    "scanner_mode" to scannerMode,
                    "allow_gallery_import" to allowGallery.toString(),
                    "run_ocr" to runOcr.toString(),
                    "return_searchable_pdf" to returnSearchablePdf.toString(),
                    "return_text_file" to returnTextFile.toString(),
                    "timestamp_policy" to timestampPolicy
                )
            )
        }

        fun complete(values: Map<String, String>, succeeded: Boolean) {
            val request = As100DocumentScannerMethod.request(
                action = As100DocumentScannerMethod.ID,
                context = context.request.invocationContext.asMap(As100DocumentScannerMethod.ID) + context.action.settings,
                signals = emptyList(),
                inputs = emptyList()
            )
            val execution = As100DocumentScannerMethod.result(request, values, context.request.invocationContext)
            resultFieldsJson = documentScannerValuesJson(values)
            status = if (succeeded) "Document scan complete." else values[DocumentScannerFields.ERROR] ?: "Document scan failed."
            if (context.submitsImmediately && succeeded) onConfirmed(execution)
        }

        val scannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { activityResult ->
            if (activityResult.resultCode != Activity.RESULT_OK) {
                val values = failureValues(pageLimitText, scannerMode, allowGallery, "Document scan was cancelled.")
                complete(values, false)
                if (context.submitsImmediately) onCancel()
                return@rememberLauncherForActivityResult
            }
            val scanResult = activityResult.data?.let { GmsDocumentScanningResult.fromActivityResultIntent(it) }
            if (scanResult == null) {
                complete(failureValues(pageLimitText, scannerMode, allowGallery, "No document scanner result was returned."), false)
            } else {
                status = "Copying scan outputs…"
                handleScanResult(appContext, scope, scanResult, pageLimitText, scannerMode, allowGallery, runOcr, returnSearchablePdf, returnTextFile, timestampPolicy, ::complete)
            }
        }

        fun start() {
            resultFieldsJson = null
            val activity = appContext.findActivity()
            if (activity == null) {
                complete(failureValues(pageLimitText, scannerMode, allowGallery, "No Android activity was available to launch the scanner."), false)
                return
            }
            val pageLimit = pageLimitText.toIntOrNull()?.coerceIn(1, 50) ?: 10
            val options = GmsDocumentScannerOptions.Builder()
                .setGalleryImportAllowed(allowGallery)
                .setPageLimit(pageLimit)
                .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG, GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
                .setScannerMode(scannerMode.toScannerMode())
                .build()
            status = "Opening document scanner…"
            GmsDocumentScanning.getClient(options)
                .getStartScanIntent(activity)
                .addOnSuccessListener { sender ->
                    scannerLauncher.launch(IntentSenderRequest.Builder(sender).build())
                }
                .addOnFailureListener { error ->
                    complete(failureValues(pageLimitText, scannerMode, allowGallery, "Could not open ML Kit document scanner: ${error.message.orEmpty()}"), false)
                }
        }

        LaunchedEffect(context.startsImmediately, context.action.settings, runtimeSettingsVisible) {
            if (context.startsImmediately && !runtimeSettingsVisible && !launched && result == null) {
                launched = true
                start()
            }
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
                launched = true
                start()
            },
            onConfirm = { result?.let(onConfirmed) },
            onCancel = onCancel
        ) {
            Text("Scan paper pages, straighten them, and return a searchable PDF plus extracted text.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            if (!context.startsImmediately || runtimeSettingsVisible) {
                if (!context.settingIsFixedInNativePreset("page_limit")) {
                OutlinedTextField(
                    value = pageLimitText,
                    onValueChange = { pageLimitText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Maximum pages") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                }
                if (!context.settingIsFixedInNativePreset("scanner_mode")) {
                ScannerModeChooser(scannerMode = scannerMode, onScannerModeSelected = { scannerMode = it })
                }
                if (!context.settingIsFixedInNativePreset("allow_gallery_import")) {
                DocumentScannerToggle(
                    checked = allowGallery,
                    onCheckedChange = { allowGallery = it },
                    label = "Allow gallery import",
                    description = "Permit choosing existing page images as well as using the camera."
                )
                }
                if (!context.settingIsFixedInNativePreset("run_ocr")) {
                DocumentScannerToggle(
                    checked = runOcr,
                    onCheckedChange = { runOcr = it },
                    label = "OCR",
                    description = "Read printed text from each page on device."
                )
                }
                if (!context.settingIsFixedInNativePreset("return_searchable_pdf")) {
                DocumentScannerToggle(
                    checked = returnSearchablePdf,
                    onCheckedChange = { returnSearchablePdf = it },
                    label = "Searchable PDF",
                    description = "Create a PDF attachment containing the scanned pages and OCR text."
                )
                }
                if (!context.settingIsFixedInNativePreset("return_text_file")) {
                DocumentScannerToggle(
                    checked = returnTextFile,
                    onCheckedChange = { returnTextFile = it },
                    label = "OCR text file",
                    description = "Also attach the extracted text as a plain .txt file."
                )
                }
                if (!context.settingIsFixedInNativePreset("timestamp_policy")) {
                TimestampPolicyChooser(timestampPolicy = timestampPolicy, onPolicySelected = { timestampPolicy = it })
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                "Configured: up to ${pageLimitText.toIntOrNull()?.coerceIn(1, 50) ?: 10} page(s), mode $scannerMode, OCR ${if (runOcr) "on" else "off"}, searchable PDF ${if (returnSearchablePdf) "on" else "off"}, TSA proof $timestampPolicy.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(12.dp))
            if (!context.startsImmediately || runtimeSettingsVisible || result != null) {
                Button(onClick = {
                    launched = true
                    start()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (result == null) "Open document scanner" else "Scan again")
                }
            }
            Text(status, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

private fun documentScannerValuesJson(values: Map<String, String>): String =
    JSONObject().apply {
        values.forEach { (key, value) -> put(key, value) }
    }.toString()

private fun documentScannerValuesFromJson(json: String): Map<String, String> =
    runCatching {
        val root = JSONObject(json)
        root.keys().asSequence().associateWith { key -> root.optString(key) }
    }.getOrElse { emptyMap() }

@Composable
private fun DocumentScannerToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ScannerModeChooser(scannerMode: String, onScannerModeSelected: (String) -> Unit) {
    Text("Scanner mode", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth()) {
        ScannerModeButton("full", "Full scanner", scannerMode, onScannerModeSelected, Modifier.weight(1f).padding(2.dp))
    }
    Row(Modifier.fillMaxWidth()) {
        ScannerModeButton("base_with_filter", "Basic + filters", scannerMode, onScannerModeSelected, Modifier.weight(1f).padding(2.dp))
        ScannerModeButton("base", "Basic", scannerMode, onScannerModeSelected, Modifier.weight(1f).padding(2.dp))
    }
}

@Composable
private fun TimestampPolicyChooser(timestampPolicy: String, onPolicySelected: (String) -> Unit) {
    Text("TSA timestamp proof", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth()) {
        listOf("disabled" to "Disabled", "preferred" to "Preferred", "required" to "Required").forEach { (value, label) ->
            if (timestampPolicy == value) {
                Button(onClick = { onPolicySelected(value) }, modifier = Modifier.weight(1f).padding(2.dp)) { Text("✓ $label") }
            } else {
                OutlinedButton(onClick = { onPolicySelected(value) }, modifier = Modifier.weight(1f).padding(2.dp)) { Text(label) }
            }
        }
    }
    Text(
        when (timestampPolicy) {
            "required" -> "The scan fails if the TSA proof cannot be obtained."
            "preferred" -> "The scan succeeds without proof if the TSA is unavailable."
            else -> "No TSA proof is requested."
        },
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun ScannerModeButton(
    value: String,
    label: String,
    selectedValue: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedValue == value) {
        Button(onClick = { onSelected(value) }, modifier = modifier) { Text("✓ $label") }
    } else {
        OutlinedButton(onClick = { onSelected(value) }, modifier = modifier) { Text(label) }
    }
}

private fun handleScanResult(
    context: Context,
    scope: CoroutineScope,
    result: GmsDocumentScanningResult,
    pageLimitText: String,
    scannerMode: String,
    allowGallery: Boolean,
    runOcr: Boolean,
    returnSearchablePdf: Boolean,
    returnTextFile: Boolean,
    timestampPolicy: String,
    complete: (Map<String, String>, Boolean) -> Unit
) {
    val scanId = System.currentTimeMillis().toString()
    val pdfFilename = "$scanId.pdf"
    val copiedPageUris = result.pages.orEmpty().mapIndexedNotNull { index, page ->
        copyUriToCache(context, page.imageUri, "methodmesh-document-$scanId-page-${index + 1}.jpg")
    }
    val scannerPdfUri = result.pdf?.uri?.let { copyUriToCache(context, it, pdfFilename) }.orEmpty()
    val baseValues = linkedMapOf(
        DocumentScannerFields.STATUS to "succeeded",
        DocumentScannerFields.PAGE_COUNT to copiedPageUris.size.toString(),
        DocumentScannerFields.PAGE_IMAGE_URIS_JSON to JSONArray(copiedPageUris).toString(),
        DocumentScannerFields.SCANNER_PDF_URI to scannerPdfUri,
        DocumentScannerFields.SEARCHABLE_PDF_URI to "",
        DocumentScannerFields.PDF_FILENAME to pdfFilename,
        DocumentScannerFields.OCR_TEXT to "",
        DocumentScannerFields.OCR_TEXT_FILE_URI to "",
        DocumentScannerFields.OCR_PAGE_COUNT to "0",
        DocumentScannerFields.SCANNER_MODE to scannerMode,
        DocumentScannerFields.GALLERY_IMPORT_ALLOWED to allowGallery.toString(),
        DocumentScannerFields.PAGE_LIMIT to pageLimitText,
        DocumentScannerFields.SCANNED_TIME_ISO to Instant.now().toString(),
        DocumentScannerFields.TIMESTAMP_STATUS to "disabled",
        DocumentScannerFields.TIMESTAMP_PROOF_URI to "",
        DocumentScannerFields.TIMESTAMP_PROOF_FILENAME to "",
        DocumentScannerFields.TIMESTAMP_AUTHORITY to TrustedTimestampAuthorities.FREETSA.name,
        DocumentScannerFields.TIMESTAMP_TIME_ISO to "",
        DocumentScannerFields.TIMESTAMP_SHA256 to "",
        DocumentScannerFields.TIMESTAMP_ERROR to "",
        DocumentScannerFields.ERROR to ""
    )
    fun finish(values: Map<String, String>) {
        if (timestampPolicy == "disabled") {
            complete(values + timestampFields("disabled"), true)
            return
        }
        scope.launch {
            val timestamped = runCatching {
                withContext(Dispatchers.IO) { timestampPdf(context, values) }
            }
                .fold(
                    onSuccess = { it },
                    onFailure = { error ->
                        timestampFields(
                            status = "failed",
                            error = "${error::class.java.simpleName}: ${error.message ?: "Timestamp request failed."}"
                        )
                    }
                )
            withContext(Dispatchers.Main) {
                val requiredFailure = timestampPolicy == "required" && timestamped[DocumentScannerFields.TIMESTAMP_STATUS] != "succeeded"
                complete(
                    values + timestamped + if (requiredFailure) {
                        mapOf(
                            DocumentScannerFields.STATUS to "failed",
                            DocumentScannerFields.ERROR to "Required TSA timestamp proof could not be obtained."
                        )
                    } else emptyMap(),
                    !requiredFailure
                )
            }
        }
    }
    if (copiedPageUris.isEmpty()) {
        complete(baseValues + (DocumentScannerFields.STATUS to "failed") + (DocumentScannerFields.ERROR to "No page images were returned by the scanner."), false)
        return
    }
    if (!runOcr) {
        val searchable = if (returnSearchablePdf) createSearchablePdf(context, copiedPageUris, emptyList(), scanId).orEmpty() else ""
        finish(baseValues.withPreferredSearchablePdf(searchable))
        return
    }
    ocrPages(context, copiedPageUris) { pageTexts, error ->
        if (error != null) {
            complete(baseValues + (DocumentScannerFields.STATUS to "failed") + (DocumentScannerFields.ERROR to error), false)
            return@ocrPages
        }
        val combinedText = pageTexts.mapIndexed { index, text -> "Page ${index + 1}\n$text" }.joinToString("\n\n")
        val textFileUri = if (returnTextFile) createTextFile(context, combinedText, scanId).orEmpty() else ""
        val searchable = if (returnSearchablePdf) createSearchablePdf(context, copiedPageUris, pageTexts, scanId).orEmpty() else ""
        finish(
            baseValues.withPreferredSearchablePdf(searchable) + mapOf(
                DocumentScannerFields.SEARCHABLE_PDF_URI to searchable,
                DocumentScannerFields.OCR_TEXT to combinedText,
                DocumentScannerFields.OCR_TEXT_FILE_URI to textFileUri,
                DocumentScannerFields.OCR_PAGE_COUNT to pageTexts.size.toString()
            )
        )
    }
}

private fun Map<String, String>.withPreferredSearchablePdf(searchablePdfUri: String): Map<String, String> =
    if (searchablePdfUri.isBlank()) {
        this + (DocumentScannerFields.SEARCHABLE_PDF_URI to searchablePdfUri)
    } else {
        this + mapOf(
            DocumentScannerFields.SCANNER_PDF_URI to "",
            DocumentScannerFields.SEARCHABLE_PDF_URI to searchablePdfUri
        )
    }

private fun ocrPages(context: Context, pageUris: List<String>, done: (List<String>, String?) -> Unit) {
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    val texts = MutableList(pageUris.size) { "" }
    var remaining = pageUris.size
    var failed = false
    pageUris.forEachIndexed { index, uri ->
        val image = runCatching { InputImage.fromFilePath(context, Uri.parse(uri)) }.getOrElse { error ->
            if (!failed) {
                failed = true
                done(emptyList(), "Could not load scanned page for OCR: ${error.message.orEmpty()}")
            }
            return@forEachIndexed
        }
        recognizer.process(image)
            .addOnSuccessListener { result ->
                texts[index] = result.text
                remaining -= 1
                if (remaining == 0 && !failed) {
                    recognizer.close()
                    done(texts, null)
                }
            }
            .addOnFailureListener { error ->
                if (!failed) {
                    failed = true
                    recognizer.close()
                    done(emptyList(), "OCR failed: ${error.message.orEmpty()}")
                }
            }
    }
}

private fun copyUriToCache(context: Context, source: Uri, filename: String): String? = runCatching {
    val file = File(context.cacheDir, filename)
    context.contentResolver.openInputStream(source)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    } ?: return null
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
}.getOrNull()

private fun createTextFile(context: Context, text: String, scanId: String): String? = runCatching {
    val file = File(context.cacheDir, "methodmesh-document-$scanId-ocr.txt")
    file.writeText(text)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
}.getOrNull()

private fun createSearchablePdf(context: Context, imageUris: List<String>, pageTexts: List<String>, scanId: String): String? = runCatching {
    val file = File(context.cacheDir, "$scanId.pdf")
    val pdf = PdfDocument()
    imageUris.forEachIndexed { index, imageUri ->
        val bitmap = context.contentResolver.openInputStream(Uri.parse(imageUri))?.use { BitmapFactory.decodeStream(it) } ?: return@forEachIndexed
        val pageWidth = 1240
        val pageHeight = (pageWidth.toFloat() / bitmap.width.toFloat() * bitmap.height.toFloat()).toInt().coerceAtLeast(1)
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create())
        val target = RectF(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat())
        page.canvas.drawBitmap(bitmap.fitWidth(pageWidth), null, target, null)
        val text = pageTexts.getOrNull(index).orEmpty()
        if (text.isNotBlank()) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 6f
                alpha = 1
            }
            var y = 8f
            text.lineSequence().flatMap { it.chunked(180).asSequence() }.take(120).forEach { line ->
                page.canvas.drawText(line, 4f, y, paint)
                y += 7f
            }
        }
        pdf.finishPage(page)
    }
    if (pageTexts.any { it.isNotBlank() }) {
        val appendixWidth = 595
        val appendixHeight = 842
        var pageNumber = imageUris.size + 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(appendixWidth, appendixHeight, pageNumber).create())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
        var y = 40f
        pageTexts.mapIndexed { index, text -> "Page ${index + 1}\n$text" }
            .joinToString("\n\n")
            .lineSequence()
            .flatMap { it.chunked(85).asSequence() }
            .forEach { line ->
                if (y > appendixHeight - 40) {
                    pdf.finishPage(page)
                    pageNumber += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(appendixWidth, appendixHeight, pageNumber).create())
                    y = 40f
                }
                page.canvas.drawText(line, 40f, y, paint)
                y += 16f
            }
        pdf.finishPage(page)
    }
    file.outputStream().use { pdf.writeTo(it) }
    pdf.close()
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
}.getOrNull()

private fun Bitmap.fitWidth(width: Int): Bitmap {
    if (this.width == width) return this
    val ratio = width.toFloat() / this.width.toFloat()
    val height = (this.height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(this, width, height, true)
}

private fun timestampFields(
    status: String,
    authority: String = TrustedTimestampAuthorities.FREETSA.name,
    proofUri: String = "",
    proofFilename: String = "",
    timeIso: String = "",
    sha256: String = "",
    error: String = ""
): Map<String, String> = mapOf(
    DocumentScannerFields.TIMESTAMP_STATUS to status,
    DocumentScannerFields.TIMESTAMP_PROOF_URI to proofUri,
    DocumentScannerFields.TIMESTAMP_PROOF_FILENAME to proofFilename,
    DocumentScannerFields.TIMESTAMP_AUTHORITY to authority,
    DocumentScannerFields.TIMESTAMP_TIME_ISO to timeIso,
    DocumentScannerFields.TIMESTAMP_SHA256 to sha256,
    DocumentScannerFields.TIMESTAMP_ERROR to error
)

private fun timestampPdf(context: Context, values: Map<String, String>): Map<String, String> {
    val pdfUri = values[DocumentScannerFields.SEARCHABLE_PDF_URI].orEmpty()
        .ifBlank { values[DocumentScannerFields.SCANNER_PDF_URI].orEmpty() }
    require(pdfUri.isNotBlank()) { "No PDF was available to timestamp." }

    val (sizeBytes, digest) = TrustedTimestampEngine.hashUri(
        context.contentResolver,
        Uri.parse(pdfUri)
    )
    val authority = TrustedTimestampAuthorities.FREETSA
    val pdfFilename = values[DocumentScannerFields.PDF_FILENAME].orEmpty().ifBlank { "document-scan.pdf" }
    val source = TimestampSource(
        displayName = pdfFilename,
        sizeBytes = sizeBytes,
        sha256 = digest.toHex()
    )
    val (request, responseDer) = TrustedTimestampEngine.requestTimestamp(
        digest = digest,
        authorityUrl = authority.endpoint,
        timeoutMs = 10_000
    )
    val evidence = TrustedTimestampEngine.parseAndValidate(
        request = request,
        responseDer = responseDer,
        digest = digest,
        authorityUrl = authority.endpoint,
        timeoutMs = 10_000
    )
    val proofBytes = TrustedTimestampEngine.createProofZip(source, evidence)
    val filename = source.displayName.substringBeforeLast('.', source.displayName) + ".proof.zip"
    val cacheFile = File(context.cacheDir, filename)
    cacheFile.outputStream().use { it.write(proofBytes) }
    val proofUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        cacheFile
    ).toString()
    return timestampFields(
        status = "succeeded",
        authority = evidence.authorityName,
        proofUri = proofUri,
        proofFilename = filename,
        timeIso = evidence.generationTimeIso,
        sha256 = digest.toHex()
    )
}

private fun String.toScannerMode(): Int = when (this) {
    "base" -> GmsDocumentScannerOptions.SCANNER_MODE_BASE
    "base_with_filter" -> GmsDocumentScannerOptions.SCANNER_MODE_BASE_WITH_FILTER
    else -> GmsDocumentScannerOptions.SCANNER_MODE_FULL
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun failureValues(pageLimitText: String, scannerMode: String, allowGallery: Boolean, message: String): Map<String, String> = linkedMapOf(
    DocumentScannerFields.STATUS to "failed",
    DocumentScannerFields.PAGE_COUNT to "0",
    DocumentScannerFields.PAGE_IMAGE_URIS_JSON to "[]",
    DocumentScannerFields.SCANNER_PDF_URI to "",
    DocumentScannerFields.SEARCHABLE_PDF_URI to "",
    DocumentScannerFields.PDF_FILENAME to "",
    DocumentScannerFields.OCR_TEXT to "",
    DocumentScannerFields.OCR_TEXT_FILE_URI to "",
    DocumentScannerFields.OCR_PAGE_COUNT to "0",
    DocumentScannerFields.SCANNER_MODE to scannerMode,
    DocumentScannerFields.GALLERY_IMPORT_ALLOWED to allowGallery.toString(),
    DocumentScannerFields.PAGE_LIMIT to pageLimitText,
    DocumentScannerFields.SCANNED_TIME_ISO to Instant.now().toString(),
    DocumentScannerFields.TIMESTAMP_STATUS to "disabled",
    DocumentScannerFields.TIMESTAMP_PROOF_URI to "",
    DocumentScannerFields.TIMESTAMP_PROOF_FILENAME to "",
    DocumentScannerFields.TIMESTAMP_AUTHORITY to TrustedTimestampAuthorities.FREETSA.name,
    DocumentScannerFields.TIMESTAMP_TIME_ISO to "",
    DocumentScannerFields.TIMESTAMP_SHA256 to "",
    DocumentScannerFields.TIMESTAMP_ERROR to "",
    DocumentScannerFields.ERROR to message
)
