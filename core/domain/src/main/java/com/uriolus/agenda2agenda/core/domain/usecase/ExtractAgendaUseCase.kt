package com.uriolus.agenda2agenda.core.domain.usecase

import arrow.core.Either
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.core.domain.model.DomainError
import com.uriolus.agenda2agenda.core.domain.repository.AgendaRepository

class ExtractAgendaUseCase(private val repository: AgendaRepository) {
    suspend operator fun invoke(
            url: String,
            refresh: Boolean = false
    ): Either<DomainError, List<AgendaEvent>> {
        if (url.isBlank()) {
            return Either.Left(DomainError.ValidationFailed("URL cannot be empty"))
        }
        return repository.extractFromUrl(url.trim(), refresh)
    }
}
