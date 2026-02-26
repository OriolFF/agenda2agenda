package com.uriolus.agenda2agenda.di

import androidx.room.Room
import com.uriolus.agenda2agenda.core.data.local.AgendaDatabase
import com.uriolus.agenda2agenda.core.data.repository.AgendaRepositoryImpl
import com.uriolus.agenda2agenda.core.domain.repository.AgendaRepository
import com.uriolus.agenda2agenda.core.domain.usecase.CalculateOverlapsUseCase
import com.uriolus.agenda2agenda.core.domain.usecase.ExtractAgendaUseCase
import com.uriolus.agenda2agenda.core.network.AgendaRemoteDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {

    // Database
    single<AgendaDatabase> {
        Room.databaseBuilder(
                        androidContext(),
                        AgendaDatabase::class.java,
                        AgendaDatabase.DATABASE_NAME
                )
                .build()
    }
    single { get<AgendaDatabase>().agendaDao() }

    // Network
    single<HttpClient> {
        HttpClient(Android) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
    }

    // Settings
    single<com.uriolus.agenda2agenda.core.domain.repository.SettingsRepository> {
        com.uriolus.agenda2agenda.core.data.repository.SettingsRepositoryImpl(androidContext())
    }

    single { AgendaRemoteDataSource(get(), get()) }

    // Repository
    single<AgendaRepository> { AgendaRepositoryImpl(get(), get()) }

    // UseCases
    factory { ExtractAgendaUseCase(get()) }
    factory { CalculateOverlapsUseCase() }

    // ViewModels
    viewModel { com.uriolus.agenda2agenda.feature.extractor.mvi.ExtractorViewModel(get()) }
    viewModel { com.uriolus.agenda2agenda.feature.agenda.mvi.AgendaViewModel(get(), get()) }
    viewModel { com.uriolus.agenda2agenda.feature.settings.mvi.SettingsViewModel(get()) }
}
