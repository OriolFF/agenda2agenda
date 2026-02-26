package com.uriolus.agenda2agenda.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaDao {
    @Query("SELECT * FROM agenda_events") fun getAllEvents(): Flow<List<AgendaEventEntity>>

    @Query("SELECT * FROM agenda_events WHERE sourceUrl = :url")
    fun getEventsByUrl(url: String): List<AgendaEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<AgendaEventEntity>): List<Long>

    @Query("UPDATE agenda_events SET notes = :note WHERE id = :eventId")
    suspend fun updateNote(eventId: String, note: String): Int

    @Query("DELETE FROM agenda_events WHERE sourceUrl = :url")
    suspend fun deleteEventsByUrl(url: String): Int
}
