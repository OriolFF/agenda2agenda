package com.uriolus.agenda2agenda.feature.settings.mvi

import com.uriolus.agenda2agenda.core.domain.model.LlmProvider

sealed class SettingsIntent {
    data class UpdateProvider(val provider: LlmProvider) : SettingsIntent()
    data class UpdateApiKey(val apiKey: String) : SettingsIntent()
    data class UpdateModelId(val modelId: String) : SettingsIntent()
    data class UpdateCustomHostUrl(val url: String) : SettingsIntent()
    data object SaveConfig : SettingsIntent()
}
