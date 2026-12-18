package com.chessmastery.academy

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressMetricsTest {
    @Test
    fun completionPercentUsesCompletedLessonsOverTotalLessons() {
        assertEquals(0, completionPercent(0, 10))
        assertEquals(50, completionPercent(5, 10))
        assertEquals(100, completionPercent(10, 10))
    }

    @Test
    fun completionPercentHandlesEmptyAndOutOfRangeInputs() {
        assertEquals(0, completionPercent(4, 0))
        assertEquals(0, completionPercent(-2, 10))
        assertEquals(100, completionPercent(12, 10))
    }
}
