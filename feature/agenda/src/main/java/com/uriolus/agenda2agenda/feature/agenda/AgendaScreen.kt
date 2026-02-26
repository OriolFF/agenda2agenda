package com.uriolus.agenda2agenda.feature.agenda

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.feature.agenda.mvi.AgendaEvent as UiEvent
import com.uriolus.agenda2agenda.feature.agenda.mvi.AgendaIntent
import com.uriolus.agenda2agenda.feature.agenda.mvi.AgendaViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(viewModel: AgendaViewModel) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowToast -> snackbarHostState.showSnackbar(event.msg)
            }
        }
    }

    Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = { TopAppBar(title = { Text("Agenda Selection") }) }
    ) { padding ->
        LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.availableEvents, key = { it.id }) { event ->
                val isSelected = state.selectedEventIds.contains(event.id)
                val isOverlapping = state.overlaps.contains(event.id)

                AgendaEventCard(
                        event = event,
                        isSelected = isSelected,
                        isOverlapping = isOverlapping,
                        onToggleSelect = {
                            viewModel.onIntent(AgendaIntent.ToggleSelection(event.id))
                        },
                        onNoteChange = { note ->
                            viewModel.onIntent(AgendaIntent.UpdateNote(event.id, note))
                        }
                )
            }
        }
    }
}

@Composable
fun AgendaEventCard(
        event: AgendaEvent,
        isSelected: Boolean,
        isOverlapping: Boolean,
        onToggleSelect: () -> Unit,
        onNoteChange: (String) -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm")

    val cardColor =
            if (isSelected) {
                if (isOverlapping) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }

    Card(
            modifier = Modifier.fillMaxWidth().clickable { onToggleSelect() },
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation =
                    CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                )

                if (isSelected && isOverlapping) {
                    Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Overlap Warning",
                            tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Time
            Text(
                    text =
                            "${event.startTime.format(dateFormatter)} - ${event.endTime.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(text = event.description, style = MaterialTheme.typography.bodyMedium)

            // Notes area (visible when selected)
            AnimatedVisibility(visible = isSelected) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Divider(modifier = Modifier.padding(bottom = 8.dp))
                    var noteText by remember { mutableStateOf(event.notes) }

                    OutlinedTextField(
                            value = noteText,
                            onValueChange = {
                                noteText = it
                                onNoteChange(it)
                            },
                            label = { Text("Personal Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                    )
                }
            }
        }
    }
}
