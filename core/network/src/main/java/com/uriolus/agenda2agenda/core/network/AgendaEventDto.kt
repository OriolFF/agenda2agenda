package com.uriolus.agenda2agenda.core.network

import kotlinx.serialization.Serializable

@Serializable
data class AgendaEventDto(
        val title: String,
        val description: String,
        val startTime: String, // ISO-8601 expected
        val endTime: String // ISO-8601 expected
)
