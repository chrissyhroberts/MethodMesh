package com.example.methodmesh.modules.documentscanner

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

class DocumentScannerOdkFormContractTest {
    @Test
    fun `document scanner example returns document media text and audit json`() {
        val docs = listOf(
            File("src/main/java/com/example/methodmesh/modules/documentscanner/docs"),
            File("app/src/main/java/com/example/methodmesh/modules/documentscanner/docs")
        ).firstOrNull(File::isDirectory) ?: error("Cannot locate document-scanner docs")
        val workbook = File(docs, "example_odk_document_scan.xlsx")

        assertTrue("Expected example_odk_document_scan.xlsx", workbook.isFile)

        val xml = ZipFile(workbook).use { zip ->
            zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.endsWith(".xml") }
                .joinToString("\n") { entry ->
                    zip.getInputStream(entry).bufferedReader().readText()
                }
        }

        assertTrue("Workbook must invoke document.scan", "method_id='document.scan'" in xml)
        assertTrue("Workbook must map the timestamp policy input", "input_timestamp_policy='preferred'" in xml)
        assertTrue("Workbook must request full payload metadata", "input_payload_mode='FULL'" in xml)
        assertTrue("Workbook must return the searchable PDF URI", ">document_scan_searchable_pdf_uri<" in xml)
        assertTrue("Workbook must return OCR text", ">document_scan_ocr_text<" in xml)
        assertTrue("Workbook must return timestamp proof URI", ">document_scan_timestamp_proof_uri<" in xml)
        assertTrue("Workbook must return timestamp status", ">document_scan_timestamp_status<" in xml)
        assertTrue("Workbook must return the background audit JSON", ">methodmesh_full_json<" in xml)
        assertTrue("Workbook must save the canonical form title", ">Document scanner<" in xml)

        val requiredAttachmentFields = listOf(
            "document_scan_searchable_pdf_uri",
            "document_scan_ocr_text_file_uri",
            "document_scan_timestamp_proof_uri"
        )
        val attachmentTypes = workbookAttachmentTypes(workbook)
        requiredAttachmentFields.forEach { field ->
            assertTrue("Workbook must declare $field as a file question", attachmentTypes[field] == "file")
        }
    }

    private fun workbookAttachmentTypes(workbook: File): Map<String, String> = ZipFile(workbook).use { zip ->
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val sharedStrings = factory.newDocumentBuilder().parse(zip.getInputStream(zip.getEntry("xl/sharedStrings.xml")))
            .getElementsByTagNameNS("http://schemas.openxmlformats.org/spreadsheetml/2006/main", "si")
            .let { nodes -> (0 until nodes.length).associateWith { index ->
                nodes.item(index).textContent
            } }
        val sheet = factory.newDocumentBuilder().parse(zip.getInputStream(zip.getEntry("xl/worksheets/sheet1.xml")))
        val cells = sheet.getElementsByTagNameNS("http://schemas.openxmlformats.org/spreadsheetml/2006/main", "row")
        buildMap {
            for (rowIndex in 0 until cells.length) {
                val row = cells.item(rowIndex)
                val rowCells = row.childNodes
                var type = ""
                var name = ""
                for (cellIndex in 0 until rowCells.length) {
                    val cell = rowCells.item(cellIndex)
                    if (cell.localName != "c") continue
                    val ref = cell.attributes?.getNamedItem("r")?.nodeValue.orEmpty()
                    val valueNode = cell.childNodes.let { children ->
                        (0 until children.length).map { children.item(it) }.firstOrNull { it.localName == "v" }
                    }
                    val raw = valueNode?.textContent.orEmpty()
                    val value = if (cell.attributes?.getNamedItem("t")?.nodeValue == "s") {
                        sharedStrings[raw.toIntOrNull()] ?: raw
                    } else raw
                    when {
                        ref.startsWith("A") -> type = value
                        ref.startsWith("B") -> name = value
                    }
                }
                if (name.isNotBlank()) put(name, type)
            }
        }
    }
}
