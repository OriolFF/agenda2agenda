package com.uriolus.agenda2agenda.core.domain.model

sealed interface DomainError {
    data class Network(val message: String) : DomainError
    data class ExtractionFailed(val message: String) : DomainError
    data class DatabaseHitFailed(val message: String) : DomainError
    data class ValidationFailed(val message: String) : DomainError
}
