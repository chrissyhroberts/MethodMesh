package com.example.methodmesh.modules.imageredaction

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageRedactionRendererTest {
    @Test fun redactMasksOnlySelectedCells() {
        assertTrue(shouldMaskCell(ImageRedactionModes.REDACT, selected = true))
        assertFalse(shouldMaskCell(ImageRedactionModes.REDACT, selected = false))
    }

    @Test fun inverseMasksOnlyUnselectedCells() {
        assertFalse(shouldMaskCell(ImageRedactionModes.INVERSE, selected = true))
        assertTrue(shouldMaskCell(ImageRedactionModes.INVERSE, selected = false))
    }

    @Test fun highlightDimsOnlyUnselectedCells() {
        assertFalse(shouldDimCell(ImageRedactionModes.HIGHLIGHT, selected = true))
        assertTrue(shouldDimCell(ImageRedactionModes.HIGHLIGHT, selected = false))
    }
}
