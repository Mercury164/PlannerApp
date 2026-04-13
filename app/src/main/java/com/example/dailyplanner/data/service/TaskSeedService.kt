package com.example.dailyplanner.data.service

import android.content.res.AssetManager
import com.example.dailyplanner.data.local.TaskDao
import com.example.dailyplanner.data.local.TaskEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class TaskSeedService(
    private val assetManager: AssetManager,
) {
    suspend fun seedIfNeeded(taskDao: TaskDao) = withContext(Dispatchers.IO) {
        if (taskDao.count() > 0) return@withContext

        val json = assetManager.open("tasks.json")
            .bufferedReader()
            .use { it.readText() }

        val tasks = parseTasks(json)
        taskDao.insertAll(tasks)
    }

    private fun parseTasks(json: String): List<TaskEntity> {
        val zoneId = ZoneId.systemDefault()
        val array = JSONArray(json)
        val rawTasks = buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    TaskEntity(
                        id = item.getLong("id"),
                        dateStart = item.getString("date_start").toLong(),
                        dateFinish = item.getString("date_finish").toLong(),
                        name = item.getString("name"),
                        description = item.getString("description"),
                    ),
                )
            }
        }

        if (rawTasks.isEmpty()) return emptyList()

        val baseDate = rawTasks.minOf { task ->
            Instant.ofEpochMilli(task.dateStart).atZone(zoneId).toLocalDate()
        }
        val targetBaseDate = LocalDate.now(zoneId)

        return rawTasks.map { task ->
            val startDateTime = Instant.ofEpochMilli(task.dateStart).atZone(zoneId)
            val endDateTime = Instant.ofEpochMilli(task.dateFinish).atZone(zoneId)

            val startShift = ChronoUnit.DAYS.between(baseDate, startDateTime.toLocalDate())
            val endShift = ChronoUnit.DAYS.between(baseDate, endDateTime.toLocalDate())

            val shiftedStartMillis = targetBaseDate
                .plusDays(startShift)
                .atTime(startDateTime.toLocalTime())
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()

            val shiftedEndMillis = targetBaseDate
                .plusDays(endShift)
                .atTime(endDateTime.toLocalTime())
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()

            task.copy(
                dateStart = shiftedStartMillis,
                dateFinish = shiftedEndMillis,
            )
        }
    }
}
