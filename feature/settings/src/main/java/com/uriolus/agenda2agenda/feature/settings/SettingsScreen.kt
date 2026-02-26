package com.uriolus.agenda2agenda.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uriolus.agenda2agenda.core.domain.model.LlmProvider
import com.uriolus.agenda2agenda.feature.settings.mvi.SettingsEvent
import com.uriolus.agenda2agenda.feature.settings.mvi.SettingsIntent
import com.uriolus.agenda2agenda.feature.settings.mvi.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onNavigateBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is SettingsEvent.ShowToast -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                        title = { Text("LLM Settings") },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        }
                )
            }
    ) { padding ->
        Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Provider Dropdown
            var expandedProvider by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                    expanded = expandedProvider,
                    onExpandedChange = { expandedProvider = !expandedProvider },
                    modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                        readOnly = true,
                        value = state.provider.name,
                        onValueChange = {},
                        label = { Text("AI Provider") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProvider)
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                        expanded = expandedProvider,
                        onDismissRequest = { expandedProvider = false }
                ) {
                    state.availableProviders.forEach { providerOption ->
                        DropdownMenuItem(
                                text = { Text(providerOption.name) },
                                onClick = {
                                    viewModel.onIntent(
                                            SettingsIntent.UpdateProvider(providerOption)
                                    )
                                    expandedProvider = false
                                }
                        )
                    }
                }
            }

            // Model ID
            OutlinedTextField(
                    value = state.modelId,
                    onValueChange = { viewModel.onIntent(SettingsIntent.UpdateModelId(it)) },
                    label = { Text("Model ID") },
                    placeholder = { Text("e.g. openai/gpt-3.5-turbo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
            )

            // API Key
            OutlinedTextField(
                    value = state.apiKey,
                    onValueChange = { viewModel.onIntent(SettingsIntent.UpdateApiKey(it)) },
                    label = { Text("API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
            )

            // Custom Host URL (Only show for Custom / OpenRouter)
            if (state.provider == LlmProvider.CUSTOM || state.provider == LlmProvider.OPENROUTER) {
                OutlinedTextField(
                        value = state.customHostUrl,
                        onValueChange = {
                            viewModel.onIntent(SettingsIntent.UpdateCustomHostUrl(it))
                        },
                        label = { Text("Custom Host URL") },
                        placeholder = { Text("https://openrouter.ai/api/v1/") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                    onClick = { viewModel.onIntent(SettingsIntent.SaveConfig) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Settings")
                }
            }
        }
    }
}
