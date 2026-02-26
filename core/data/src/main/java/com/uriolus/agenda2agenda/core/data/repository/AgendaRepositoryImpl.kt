package com.uriolus.agenda2agenda.core.data.repository

import arrow.core.Either
import com.uriolus.agenda2agenda.core.data.local.AgendaDao
import com.uriolus.agenda2agenda.core.data.local.toDomain
import com.uriolus.agenda2agenda.core.data.local.toEntity
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.core.domain.model.DomainError
import com.uriolus.agenda2agenda.core.domain.repository.AgendaRepository
import com.uriolus.agenda2agenda.core.network.AgendaRemoteDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AgendaRepositoryImpl(
        private val remoteDataSource: AgendaRemoteDataSource,
        private val localDataSource: AgendaDao
) : AgendaRepository {

    override suspend fun extractFromUrl(
            url: String,
            refresh: Boolean
    ): Either<DomainError, List<AgendaEvent>> =
            withContext(Dispatchers.IO) {
                if (!refresh) {
                    // Check local cache first
                    val cachedEvents = localDataSource.getEventsByUrl(url)
                    if (cachedEvents.isNotEmpty()) {
                        return@withContext Either.Right(cachedEvents.map { it.toDomain() })
                    }
                }

                // Fetch from Remote Source
                when (val remoteResult = remoteDataSource.extractEvents(url)) {
                    is Either.Right -> {
                        val events = remoteResult.value
                        // Purge old events for this URL if it's a refresh
                        localDataSource.deleteEventsByUrl(url)
                        // Cache the new events
                        localDataSource.insertEvents(events.map { it.toEntity() })
                        Either.Right(events)
                    }
                    is Either.Left -> remoteResult
                }
            }

    override fun getLocalEvents(): Flow<List<AgendaEvent>> {
        return localDataSource.getAllEvents().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun updateEventNote(eventId: String, note: String): Either<DomainError, Unit> =
            withContext(Dispatchers.IO) {
                try {
                    localDataSource.updateNote(eventId, note)
                    Either.Right(Unit)
                } catch (e: Exception) {
                    Either.Left(
                            DomainError.DatabaseHitFailed(
                                    "Failed to update note in Room: ${e.message}"
                            )
                    )
                }
            }
}
