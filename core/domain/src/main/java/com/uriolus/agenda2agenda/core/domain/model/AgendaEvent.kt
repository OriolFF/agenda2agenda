package com.uriolus.agenda2agenda.core.domain.model

import java.time.LocalDateTime

data class AgendaEvent(
    val id: String,
    val title: String,
    val description: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val sourceUrl: String,
    val notes: String = ""
)
