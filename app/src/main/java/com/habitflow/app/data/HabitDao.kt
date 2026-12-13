package com.habitflow.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY id DESC")
    fun observeActiveHabits(): Flow<List<Habit>>
    @Query("SELECT * FROM habits ORDER BY id") suspend fun allHabits(): List<Habit>
    @Query("SELECT * FROM habit_logs") suspend fun allLogs(): List<HabitLog>
    @Query("SELECT * FROM habit_logs") fun observeAllLogs(): Flow<List<HabitLog>>
    @Query("SELECT * FROM habit_logs WHERE date = :date") fun observeLogsForDate(date: String): Flow<List<HabitLog>>
    @Insert suspend fun insertHabit(habit: Habit): Long
    @Update suspend fun updateHabit(habit: Habit)
    @Delete suspend fun deleteHabit(habit: Habit)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertLog(log: HabitLog)
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND date = :date LIMIT 1") suspend fun getLog(habitId: Long, date: String): HabitLog?
    @Query("UPDATE habits SET archived = 1 WHERE id = :id") suspend fun archiveHabit(id: Long)
}
