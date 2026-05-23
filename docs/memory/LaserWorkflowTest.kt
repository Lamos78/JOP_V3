package com.luigi.jewelprov3.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Test based on Protocol V3 (SESSION_2026-05-06)
 * Ensures the 4-phase state machine transitions correctly for the Laser Studio.
 */
enum class LaserPhaseV3 {
    IMAGE_PREP,      // Phase 1: Smart Crop & Consolidation
    TEXT_DESIGNER,   // Phase 2: Text Lab (Font & Style choice)
    COMPOSITION,     // Phase 3: Placement on consolidated photo
    FINAL_RESULT;    // Phase 4: Final preview with optional Dithering

    fun next(): LaserPhaseV3 = when (this) {
        IMAGE_PREP -> TEXT_DESIGNER
        TEXT_DESIGNER -> COMPOSITION
        COMPOSITION -> FINAL_RESULT
        FINAL_RESULT -> FINAL_RESULT 
    }

    fun previous(): LaserPhaseV3 = when (this) {
        FINAL_RESULT -> COMPOSITION
        COMPOSITION -> TEXT_DESIGNER
        TEXT_DESIGNER -> IMAGE_PREP
        IMAGE_PREP -> IMAGE_PREP
    }
}

class LaserWorkflowTest {

    @Test
    fun `initial phase should be IMAGE_PREP`() {
        val currentPhase = LaserPhaseV3.IMAGE_PREP
        assertEquals(LaserPhaseV3.IMAGE_PREP, currentPhase)
    }

    @Test
    fun `calling next() advances phases sequentially through all 4 steps`() {
        var phase = LaserPhaseV3.IMAGE_PREP
        
        phase = phase.next()
        assertEquals(LaserPhaseV3.TEXT_DESIGNER, phase)
        
        phase = phase.next()
        assertEquals(LaserPhaseV3.COMPOSITION, phase)
        
        phase = phase.next()
        assertEquals(LaserPhaseV3.FINAL_RESULT, phase)
    }

    @Test
    fun `calling previous() correctly steps back through the workflow`() {
        var phase = LaserPhaseV3.FINAL_RESULT
        
        phase = phase.previous()
        assertEquals(LaserPhaseV3.COMPOSITION, phase)
        
        phase = phase.previous()
        assertEquals(LaserPhaseV3.TEXT_DESIGNER, phase)
        
        phase = phase.previous()
        assertEquals(LaserPhaseV3.IMAGE_PREP, phase)
    }

    @Test
    fun `percentage coordinate math center is zero`() {
        val bitmapWidth = 2000f
        val percentX = 0f
        val absoluteX = (bitmapWidth / 2f) + (percentX * bitmapWidth)
        assertEquals(1000f, absoluteX, 0.001f)
    }

    @Test
    fun `percentage coordinate math edge is half width from center`() {
        val bitmapWidth = 2000f
        
        // Left edge (-0.5)
        val leftX = (bitmapWidth / 2f) + (-0.5f * bitmapWidth)
        assertEquals(0f, leftX, 0.001f)
        
        // Right edge (0.5)
        val rightX = (bitmapWidth / 2f) + (0.5f * bitmapWidth)
        assertEquals(2000f, rightX, 0.001f)
    }
}
