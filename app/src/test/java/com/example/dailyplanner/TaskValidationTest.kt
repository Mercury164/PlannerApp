package com.example.dailyplanner

import com.example.dailyplanner.util.TimeUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskValidationTest {

    @Test
    fun isValidRange_returnsTrue_whenEndLaterThanStart() {
        assertTrue(TimeUtils.isValidRange(100L, 200L))
    }

    @Test
    fun isValidRange_returnsFalse_whenEndNotLaterThanStart() {
        assertFalse(TimeUtils.isValidRange(200L, 200L))
        assertFalse(TimeUtils.isValidRange(300L, 200L))
    }
}
