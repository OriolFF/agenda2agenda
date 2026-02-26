package com.uriolus.agenda2agenda.core.domain.repository

import com.uriolus.agenda2agenda.core.domain.model.LlmConfig
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getLlmConfig(): Flow<LlmConfig>
    suspend fun saveLlmConfig(config: LlmConfig)
}
