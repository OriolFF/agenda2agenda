package com.uriolus.agenda2agenda.feature.settings.mvi

import com.uriolus.agenda2agenda.core.domain.model.LlmProvider

data class SettingsState(
        val provider: LlmProvider = LlmProvider.OPENROUTER,
        val apiKey: String = "",
        val modelId: String = "",
        val customHostUrl: String = "",
        val isSaving: Boolean = false,
        val availableProviders: List<LlmProvider> = LlmProvider.entries
)
