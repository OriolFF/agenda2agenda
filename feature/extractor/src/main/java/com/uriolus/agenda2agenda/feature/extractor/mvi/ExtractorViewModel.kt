package com.uriolus.agenda2agenda.feature.extractor.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arrow.core.Either
import com.uriolus.agenda2agenda.core.domain.usecase.ExtractAgendaUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExtractorViewModel(private val extractAgendaUseCase: ExtractAgendaUseCase) : ViewModel() {

    private val _state = MutableStateFlow(ExtractorState())
    val state: StateFlow<ExtractorState> = _state.asStateFlow()

    private val _events = Channel<ExtractorEvent>()
    val events = _events.receiveAsFlow()

    fun onIntent(intent: ExtractorIntent) {
        when (intent) {
            is ExtractorIntent.EditUrl -> {
                _state.update { it.copy(url = intent.url, error = null) }
            }
            is ExtractorIntent.ClearError -> {
                _state.update { it.copy(error = null) }
            }
            is ExtractorIntent.Extract -> {
                extractUrl(intent.refresh)
            }
        }
    }

    private fun extractUrl(refresh: Boolean) {
        val currentUrl = _state.value.url.trim()
        if (currentUrl.isBlank()) {
            _state.update { it.copy(error = "URL cannot be empty") }
            return
        }

        if (!currentUrl.startsWith("http") || currentUrl.contains("\n") || currentUrl.contains(" ")
        ) {
            val errorMsg =
                    "Please enter a valid URL (e.g., https://...). Make sure you didn't paste a crash log by accident!"
            _state.update { it.copy(error = errorMsg) }
            return
        }

        _state.update { it.copy(isExtracting = true, error = null) }

        viewModelScope.launch {
            when (val result = extractAgendaUseCase(currentUrl, refresh)) {
                is Either.Right -> {
                    _state.update { it.copy(isExtracting = false) }
                    _events.send(ExtractorEvent.ExtractionSuccess(currentUrl))
                }
                is Either.Left -> {
                    val errorMsg = result.value.toString() // We can map sealed class fields later
                    _state.update { it.copy(isExtracting = false, error = errorMsg) }
                    _events.send(ExtractorEvent.ShowError(errorMsg))
                }
            }
        }
    }
}
