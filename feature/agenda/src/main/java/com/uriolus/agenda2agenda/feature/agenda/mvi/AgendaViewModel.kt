package com.uriolus.agenda2agenda.feature.agenda.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arrow.core.Either
import com.uriolus.agenda2agenda.core.domain.repository.AgendaRepository
import com.uriolus.agenda2agenda.core.domain.usecase.CalculateOverlapsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AgendaViewModel(
        private val repository: AgendaRepository,
        private val calculateOverlapsUseCase: CalculateOverlapsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AgendaState())
    val state: StateFlow<AgendaState> = _state.asStateFlow()

    private val _events = Channel<AgendaEvent>()
    val events = _events.receiveAsFlow()

    init {
        // Observe all local events (these update automatically when Room pushes changes)
        repository
                .getLocalEvents()
                .onEach { eventsList ->
                    _state.update { current ->
                        val newState = current.copy(availableEvents = eventsList)
                        // Recalculate overlaps whenever the list of available events changes
                        // (though realistically they only change when DB changes)
                        recalculateOverlaps(newState)
                    }
                }
                .launchIn(viewModelScope)
    }

    fun onIntent(intent: AgendaIntent) {
        when (intent) {
            is AgendaIntent.ToggleSelection -> {
                _state.update { current ->
                    val isSelected = current.selectedEventIds.contains(intent.eventId)
                    val newSelections =
                            if (isSelected) {
                                current.selectedEventIds - intent.eventId
                            } else {
                                current.selectedEventIds + intent.eventId
                            }
                    val newState = current.copy(selectedEventIds = newSelections)
                    recalculateOverlaps(newState)
                }
            }
            is AgendaIntent.UpdateNote -> {
                viewModelScope.launch {
                    val result = repository.updateEventNote(intent.eventId, intent.note)
                    if (result is Either.Left) {
                        _events.send(AgendaEvent.ShowToast("Failed to save note"))
                    }
                }
            }
            is AgendaIntent.ClearError -> {
                _state.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun recalculateOverlaps(currentState: AgendaState): AgendaState {
        val selectedEvents =
                currentState.availableEvents.filter {
                    currentState.selectedEventIds.contains(it.id)
                }
        val overlaps = calculateOverlapsUseCase(selectedEvents)
        return currentState.copy(overlaps = overlaps)
    }
}
