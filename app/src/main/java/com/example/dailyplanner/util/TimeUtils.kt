package com.example.dailyplanner.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeUtils {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault())

    fun startOfDayMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long = date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    fun startOfNextDayMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

    fun formatDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val value = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
        return value.format(dateFormatter)
    }

    fun formatTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val value = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime()
        return value.format(timeFormatter)
    }

    fun formatDateTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val value = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDateTime()
        return value.format(dateTimeFormatter)
    }

    fun formatTimeRange(startMillis: Long, endMillis: Long): String {
        return "${formatTime(startMillis)} - ${formatTime(endMillis)}"
    }

    fun overlaps(
        firstStartMillis: Long,
        firstEndMillis: Long,
        secondStartMillis: Long,
        secondEndMillis: Long,
    ): Boolean = firstStartMillis < secondEndMillis && firstEndMillis > secondStartMillis

    fun isValidRange(startMillis: Long, endMillis: Long): Boolean = endMillis > startMillis
}
