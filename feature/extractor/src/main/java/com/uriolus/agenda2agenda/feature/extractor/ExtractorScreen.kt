package com.uriolus.agenda2agenda.feature.extractor

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uriolus.agenda2agenda.feature.extractor.mvi.ExtractorEvent
import com.uriolus.agenda2agenda.feature.extractor.mvi.ExtractorIntent
import com.uriolus.agenda2agenda.feature.extractor.mvi.ExtractorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtractorScreen(
        viewModel: ExtractorViewModel,
        onNavigateToAgenda: (String) -> Unit,
        onNavigateToSettings: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Listen for single events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExtractorEvent.ExtractionSuccess -> onNavigateToAgenda(event.urlPrefixOrId)
                is ExtractorEvent.ShowError -> snackbarHostState.showSnackbar(event.msg)
            }
        }
    }

    Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                        title = { Text("Extract Agenda") },
                        actions = {
                            IconButton(onClick = onNavigateToSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                )
            }
    ) { padding ->
        Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                    value = state.url,
                    onValueChange = { viewModel.onIntent(ExtractorIntent.EditUrl(it)) },
                    label = { Text("Enter Event URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = state.error != null
            )

            if (state.error != null) {
                Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp).align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (state.isExtracting) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Analyzing URL via AI...", style = MaterialTheme.typography.bodyMedium)
            } else {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                            onClick = {
                                viewModel.onIntent(ExtractorIntent.Extract(refresh = false))
                            },
                            enabled = state.url.isNotBlank()
                    ) { Text("Extract") }
                    OutlinedButton(
                            onClick = {
                                viewModel.onIntent(ExtractorIntent.Extract(refresh = true))
                            },
                            enabled = state.url.isNotBlank()
                    ) { Text("Force Refresh") }
                }
            }
        }
    }
}
