package com.habitflow.app.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class HabitRepository(private val dao: HabitDao) {
    val habits: Flow<List<Habit>> = dao.observeActiveHabits()
    val allLogs: Flow<List<HabitLog>> = dao.observeAllLogs()
    fun logs(date: LocalDate = LocalDate.now()): Flow<List<HabitLog>> = dao.observeLogsForDate(date.toString())

    suspend fun add(name:String,type:HabitType,target:Double,unit:String,category:String="Personal",emoji:String="✨",days:String="1,2,3,4,5,6,7") {
        dao.insertHabit(Habit(name=name.trim(),type=type.name,target=target.coerceAtLeast(1.0),unit=unit,category=category.ifBlank{"Personal"},emoji=emoji.ifBlank{"✨"},activeDays=days))
    }
    suspend fun toggle(habit:Habit,date:LocalDate=LocalDate.now()) {
        val key=date.toString(); val old=dao.getLog(habit.id,key)
        dao.upsertLog(HabitLog(habit.id,key,if(old?.status=="DONE")"PENDING" else "DONE",if(old?.status=="DONE")0.0 else habit.target))
    }
    suspend fun archive(habit:Habit)=dao.archiveHabit(habit.id)
    suspend fun delete(habit:Habit)=dao.deleteHabit(habit)
}
