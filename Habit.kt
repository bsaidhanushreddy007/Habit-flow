package com.habitflow.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HabitType { COMPLETION, MEASURABLE, DURATION, AVOIDANCE }

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = HabitType.COMPLETION.name,
    val category: String = "Personal",
    val emoji: String = "✨",
    val color: Long = 0xFF7955F5,
    val target: Double = 1.0,
    val unit: String = "",
    val activeDays: String = "1,2,3,4,5,6,7",
    val startDate: String = java.time.LocalDate.now().toString(),
    val archived: Boolean = false
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "date"]
)
data class HabitLog(
    val habitId: Long,
    val date: String,
    val status: String,
    val progress: Double = 0.0
)
