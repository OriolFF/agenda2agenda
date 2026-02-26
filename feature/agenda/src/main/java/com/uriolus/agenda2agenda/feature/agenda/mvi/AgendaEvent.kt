package com.uriolus.agenda2agenda.feature.agenda.mvi

sealed interface AgendaEvent {
    data class ShowToast(val msg: String) : AgendaEvent
}
