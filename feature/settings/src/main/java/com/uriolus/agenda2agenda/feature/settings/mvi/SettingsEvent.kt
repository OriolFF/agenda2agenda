package com.uriolus.agenda2agenda.feature.settings.mvi

sealed class SettingsEvent {
    data class ShowToast(val message: String) : SettingsEvent()
}
