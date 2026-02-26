package com.uriolus.agenda2agenda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.uriolus.agenda2agenda.feature.agenda.AgendaScreen
import com.uriolus.agenda2agenda.feature.agenda.mvi.AgendaViewModel
import com.uriolus.agenda2agenda.feature.extractor.ExtractorScreen
import com.uriolus.agenda2agenda.feature.extractor.mvi.ExtractorViewModel
import com.uriolus.agenda2agenda.ui.theme.Agenda2AgendaTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Agenda2AgendaTheme {
                Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "extractor") {
                        composable("extractor") {
                            val extractorViewModel: ExtractorViewModel = koinViewModel()
                            ExtractorScreen(
                                    viewModel = extractorViewModel,
                                    onNavigateToAgenda = { navController.navigate("agenda") },
                                    onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("agenda") {
                            val agendaViewModel: AgendaViewModel = koinViewModel()
                            AgendaScreen(viewModel = agendaViewModel)
                        }

                        composable("settings") {
                            val settingsViewModel:
                                    com.uriolus.agenda2agenda.feature.settings.mvi.SettingsViewModel =
                                    koinViewModel()
                            com.uriolus.agenda2agenda.feature.settings.SettingsScreen(
                                    viewModel = settingsViewModel,
                                    onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
