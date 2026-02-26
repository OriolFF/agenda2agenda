package com.uriolus.agenda2agenda.feature.settings.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uriolus.agenda2agenda.core.domain.model.LlmConfig
import com.uriolus.agenda2agenda.core.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>()
    val events = _events.receiveAsFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val config = settingsRepository.getLlmConfig().first()
            _state.update {
                it.copy(
                        provider = config.provider,
                        apiKey = config.apiKey,
                        modelId = config.modelId,
                        customHostUrl = config.customHostUrl ?: ""
                )
            }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.UpdateProvider -> {
                _state.update { it.copy(provider = intent.provider) }
            }
            is SettingsIntent.UpdateApiKey -> {
                _state.update { it.copy(apiKey = intent.apiKey) }
            }
            is SettingsIntent.UpdateModelId -> {
                _state.update { it.copy(modelId = intent.modelId) }
            }
            is SettingsIntent.UpdateCustomHostUrl -> {
                _state.update { it.copy(customHostUrl = intent.url) }
            }
            is SettingsIntent.SaveConfig -> {
                saveConfig()
            }
        }
    }

    private fun saveConfig() {
        val currentState = _state.value
        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val customUrl = currentState.customHostUrl.takeIf { it.isNotBlank() }
            val newConfig =
                    LlmConfig(
                            provider = currentState.provider,
                            apiKey = currentState.apiKey,
                            modelId = currentState.modelId.ifBlank { LlmConfig.DEFAULT.modelId },
                            customHostUrl = customUrl
                    )
            settingsRepository.saveLlmConfig(newConfig)

            _state.update { it.copy(isSaving = false) }
            _events.send(SettingsEvent.ShowToast("Settings saved successfully!"))
        }
    }
}
