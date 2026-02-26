package com.uriolus.agenda2agenda.feature.agenda.mvi

sealed interface AgendaIntent {
    data class ToggleSelection(val eventId: String) : AgendaIntent
    data class UpdateNote(val eventId: String, val note: String) : AgendaIntent
    object ClearError : AgendaIntent
}
