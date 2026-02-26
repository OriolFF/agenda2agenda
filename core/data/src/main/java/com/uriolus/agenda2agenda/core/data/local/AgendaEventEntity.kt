package com.uriolus.agenda2agenda.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import java.time.LocalDateTime

@Entity(tableName = "agenda_events")
data class AgendaEventEntity(
        @PrimaryKey val id: String,
        val title: String,
        val description: String,
        val startTime: String, // Stored as ISO-8601 String
        val endTime: String, // Stored as ISO-8601 String
        val sourceUrl: String,
        val notes: String
)

fun AgendaEventEntity.toDomain(): AgendaEvent {
    return AgendaEvent(
            id = id,
            title = title,
            description = description,
            startTime = LocalDateTime.parse(startTime),
            endTime = LocalDateTime.parse(endTime),
            sourceUrl = sourceUrl,
            notes = notes
    )
}

fun AgendaEvent.toEntity(): AgendaEventEntity {
    return AgendaEventEntity(
            id = id,
            title = title,
            description = description,
            startTime = startTime.toString(),
            endTime = endTime.toString(),
            sourceUrl = sourceUrl,
            notes = notes
    )
}
