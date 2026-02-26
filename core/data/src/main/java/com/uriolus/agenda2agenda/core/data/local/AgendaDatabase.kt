package com.uriolus.agenda2agenda.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AgendaEventEntity::class], version = 1, exportSchema = false)
abstract class AgendaDatabase : RoomDatabase() {
    abstract fun agendaDao(): AgendaDao

    companion object {
        const val DATABASE_NAME = "agenda_db"
    }
}
