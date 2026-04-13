package com.example.dailyplanner

import com.example.dailyplanner.util.TimeUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeUtilsTest {

    @Test
    fun overlaps_returnsTrue_whenIntervalsIntersect() {
        val result = TimeUtils.overlaps(
            firstStartMillis = 1_000L,
            firstEndMillis = 2_000L,
            secondStartMillis = 1_500L,
            secondEndMillis = 2_500L,
        )

        assertTrue(result)
    }

    @Test
    fun overlaps_returnsFalse_whenIntervalsDoNotIntersect() {
        val result = TimeUtils.overlaps(
            firstStartMillis = 1_000L,
            firstEndMillis = 2_000L,
            secondStartMillis = 2_000L,
            secondEndMillis = 3_000L,
        )

        assertFalse(result)
    }
}
