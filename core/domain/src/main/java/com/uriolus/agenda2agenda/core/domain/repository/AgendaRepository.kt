package com.uriolus.agenda2agenda.core.domain.repository

import arrow.core.Either
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.core.domain.model.DomainError
import kotlinx.coroutines.flow.Flow

interface AgendaRepository {
    /**
     * Extracts agenda events from a given URL.
     * Uses the remote scraping + LLM stack if refresh = true or if no local cache exists.
     * Otherwise retrieves from local cache.
     */
    suspend fun extractFromUrl(url: String, refresh: Boolean = false): Either<DomainError, List<AgendaEvent>>
    
    /**
     * Retrieve events from the local database as a stream.
     */
    fun getLocalEvents(): Flow<List<AgendaEvent>>
    
    /**
     * Update the notes for a specific event
     */
    suspend fun updateEventNote(eventId: String, note: String): Either<DomainError, Unit>
}
