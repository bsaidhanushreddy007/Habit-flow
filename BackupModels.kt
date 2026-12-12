package com.habitflow.app.backup

import com.habitflow.app.data.Habit
import com.habitflow.app.data.HabitLog

data class HabitFlowBackup(
    val formatVersion: Int = 1,
    val exportedAt: String,
    val habits: List<Habit>,
    val logs: List<HabitLog>
)
