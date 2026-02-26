package com.uriolus.agenda2agenda.feature.agenda.mvi

import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent

data class AgendaState(
        val availableEvents: List<AgendaEvent> = emptyList(),
        val selectedEventIds: Set<String> = emptySet(),
        val overlaps: Set<String> = emptySet(),
        val errorMessage: String? = null
)
