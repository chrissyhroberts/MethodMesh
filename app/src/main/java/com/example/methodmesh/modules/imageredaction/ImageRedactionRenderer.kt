package com.example.methodmesh.modules.imageredaction

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

internal fun renderImageRedaction(source: Bitmap, rows: Int, columns: Int, selected: Set<String>, mode: String, maskColor: Int): Bitmap {
    val output = source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(output)
    val cellWidth = output.width.toFloat() / columns
    val cellHeight = output.height.toFloat() / rows
    val mask = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = maskColor }
    val dim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.argb(165, 0, 0, 0) }
    val selectedCells = selected.mapNotNull { cell ->
        val row = cell.substringAfter('r').substringBefore('c').toIntOrNull()?.minus(1)
        val column = cell.substringAfter('c').toIntOrNull()?.minus(1)
        if (row != null && column != null && row in 0 until rows && column in 0 until columns) row to column else null
    }.toSet()
    for (row in 0 until rows) for (column in 0 until columns) {
        val left = column * cellWidth
        val top = row * cellHeight
        val rect = android.graphics.RectF(left, top, left + cellWidth, top + cellHeight)
        when (mode) {
            ImageRedactionModes.HIGHLIGHT -> if (shouldDimCell(mode, row to column in selectedCells)) canvas.drawRect(rect, dim)
            else -> if (shouldMaskCell(mode, row to column in selectedCells)) canvas.drawRect(rect, mask)
        }
    }
    return output
}

internal fun shouldMaskCell(mode: String, selected: Boolean): Boolean = when (mode) {
    ImageRedactionModes.INVERSE -> !selected
    ImageRedactionModes.REDACT -> selected
    else -> false
}

internal fun shouldDimCell(mode: String, selected: Boolean): Boolean = mode == ImageRedactionModes.HIGHLIGHT && !selected
