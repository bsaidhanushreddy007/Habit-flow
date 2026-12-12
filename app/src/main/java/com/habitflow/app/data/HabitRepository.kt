package com.habitflow.app.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class HabitRepository(private val dao: HabitDao) {
    val habits: Flow<List<Habit>> = dao.observeActiveHabits()
    fun logs(date: LocalDate = LocalDate.now()): Flow<List<HabitLog>> =
        dao.observeLogsForDate(date.toString())

    suspend fun add(name: String, type: HabitType, target: Double, unit: String) {
        dao.insertHabit(
            Habit(
                name = name.trim(),
                type = type.name,
                target = target.coerceAtLeast(1.0),
                unit = unit
            )
        )
    }

    suspend fun toggle(habit: Habit, date: LocalDate = LocalDate.now()) {
        val key = date.toString()
        val existing = dao.getLog(habit.id, key)
        if (existing?.status == "DONE") {
            dao.upsertLog(HabitLog(habit.id, key, "PENDING", 0.0))
        } else {
            dao.upsertLog(HabitLog(habit.id, key, "DONE", habit.target))
        }
    }

    suspend fun archive(habit: Habit) = dao.archiveHabit(habit.id)
}
