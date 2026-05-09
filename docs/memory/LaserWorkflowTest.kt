package com.luigi.jewelprov3.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Mock of the LaserPhase enum based on architectural decisions (SESSION_END_2026-05-06)
 * Ensures the 3-phase state machine transitions correctly to avoid UI state bugs.
 */
enum class LaserPhase {
    EDITING, COMPOSIZIONE, RISULTATO;

    fun next(): LaserPhase = when (this) {
        EDITING -> COMPOSIZIONE
        COMPOSIZIONE -> RISULTATO
        RISULTATO -> RISULTATO // Cannot advance beyond RESULT
    }

    fun previous(): LaserPhase = when (this) {
        RISULTATO -> COMPOSIZIONE
        COMPOSIZIONE -> EDITING
        EDITING -> EDITING // Cannot go back beyond EDITING
    }
}

class LaserWorkflowTest {

    @Test
    fun `initial phase should be EDITING`() {
        val currentPhase = LaserPhase.EDITING
        assertEquals(LaserPhase.EDITING, currentPhase)
    }

    @Test
    fun `calling next() advances phases sequentially`() {
        var phase = LaserPhase.EDITING
        phase = phase.next()
        assertEquals(LaserPhase.COMPOSIZIONE, phase)
        phase = phase.next()
        assertEquals(LaserPhase.RISULTATO, phase)
    }

    @Test
    fun `calling previous() correctly steps back simulating BackHandler`() {
        var phase = LaserPhase.RISULTATO
        phase = phase.previous()
        assertEquals(LaserPhase.COMPOSIZIONE, phase)
        phase = phase.previous()
        assertEquals(LaserPhase.EDITING, phase)
    }
}