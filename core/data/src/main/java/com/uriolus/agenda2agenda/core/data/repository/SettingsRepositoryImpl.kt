package com.uriolus.agenda2agenda.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uriolus.agenda2agenda.core.domain.model.LlmConfig
import com.uriolus.agenda2agenda.core.domain.model.LlmProvider
import com.uriolus.agenda2agenda.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private object PreferencesKeys {
        val PROVIDER = stringPreferencesKey("llm_provider")
        val API_KEY = stringPreferencesKey("llm_api_key")
        val MODEL_ID = stringPreferencesKey("llm_model_id")
        val CUSTOM_HOST_URL = stringPreferencesKey("llm_custom_host_url")
    }

    override fun getLlmConfig(): Flow<LlmConfig> {
        return context.dataStore.data.map { preferences ->
            val providerName =
                    preferences[PreferencesKeys.PROVIDER] ?: LlmConfig.DEFAULT.provider.name
            val provider =
                    try {
                        LlmProvider.valueOf(providerName)
                    } catch (e: IllegalArgumentException) {
                        LlmConfig.DEFAULT.provider
                    }

            LlmConfig(
                    provider = provider,
                    apiKey = preferences[PreferencesKeys.API_KEY] ?: LlmConfig.DEFAULT.apiKey,
                    modelId = preferences[PreferencesKeys.MODEL_ID] ?: LlmConfig.DEFAULT.modelId,
                    customHostUrl = preferences[PreferencesKeys.CUSTOM_HOST_URL]
                                    ?: LlmConfig.DEFAULT.customHostUrl
            )
        }
    }

    override suspend fun saveLlmConfig(config: LlmConfig) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROVIDER] = config.provider.name
            preferences[PreferencesKeys.API_KEY] = config.apiKey
            preferences[PreferencesKeys.MODEL_ID] = config.modelId
            val customUrl = config.customHostUrl
            if (customUrl != null) {
                preferences[PreferencesKeys.CUSTOM_HOST_URL] = customUrl
            } else {
                preferences.remove(PreferencesKeys.CUSTOM_HOST_URL)
            }
        }
    }
}
