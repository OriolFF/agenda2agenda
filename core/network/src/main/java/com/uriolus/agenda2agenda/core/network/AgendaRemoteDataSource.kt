package com.uriolus.agenda2agenda.core.network

import arrow.core.Either
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import com.aallam.openai.client.OpenAIConfig
import com.aallam.openai.client.OpenAIHost
import com.fleeksoft.ksoup.Ksoup
import com.uriolus.agenda2agenda.core.domain.model.AgendaEvent
import com.uriolus.agenda2agenda.core.domain.model.DomainError
import com.uriolus.agenda2agenda.core.domain.model.LlmProvider
import com.uriolus.agenda2agenda.core.domain.repository.SettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import java.time.LocalDateTime
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement

class AgendaRemoteDataSource(
        private val httpClient: HttpClient,
        private val settingsRepository: SettingsRepository
) {
        private val jsonConfig = Json { ignoreUnknownKeys = true }

        suspend fun extractEvents(url: String): Either<DomainError, List<AgendaEvent>> {
                return try {
                        // 1. Fetch raw HTML via Ktor
                        val html =
                                try {
                                        httpClient.get(url).bodyAsText()
                                } catch (e: Exception) {
                                        return Either.Left(
                                                DomainError.Network(
                                                        "Failed to retrieve URL content: ${e.message}"
                                                )
                                        )
                                }

                        // 2. Parse and clean HTML using Ksoup
                        val document = Ksoup.parse(html)

                        // Remove scripts and styles to save tokens
                        document.select("script, style, noscript, nav, footer, header").remove()
                        val textContent = document.text()

                        if (textContent.isBlank()) {
                                return Either.Left(
                                        DomainError.ExtractionFailed("No text content found at URL")
                                )
                        }

                        // 3. Get LLM Config and build OpenAI client
                        val llmConfig = settingsRepository.getLlmConfig().first()

                        if (llmConfig.apiKey.isBlank()) {
                                return Either.Left(
                                        DomainError.ExtractionFailed(
                                                "API Key is not configured. Please set it in Settings."
                                        )
                                )
                        }

                        val openAIConfig =
                                when (llmConfig.provider) {
                                        LlmProvider.OPENAI -> OpenAIConfig(token = llmConfig.apiKey)
                                        LlmProvider.OPENROUTER, LlmProvider.CUSTOM ->
                                                OpenAIConfig(
                                                        token = llmConfig.apiKey,
                                                        host =
                                                                OpenAIHost(
                                                                        llmConfig.customHostUrl
                                                                                ?: "https://openrouter.ai/api/v1/"
                                                                )
                                                )
                                }
                        val openAI = OpenAI(openAIConfig)

                        // 4. Ask LLM to extract events
                        // We request JSON formatted as an array of AgendaEventDto objects
                        val prompt =
                                """
                Extract all agenda events from the following text. 
                Return ONLY a structured JSON array matching this schema exactly:
                [
                    {
                        "title": "Event Title",
                        "description": "Event Description",
                        "startTime": "2024-03-10T14:30:00",
                        "endTime": "2024-03-10T16:00:00"
                    }
                ]
                IMPORTANT: Return ONLY the JSON array, no markdown formatting or backticks.
                
                Text: $textContent
            """.trimIndent()

                        val request =
                                ChatCompletionRequest(
                                        model = ModelId(llmConfig.modelId),
                                        messages =
                                                listOf(
                                                        ChatMessage(
                                                                role = ChatRole.User,
                                                                content = prompt
                                                        )
                                                )
                                )

                        val completion = openAI.chatCompletion(request)
                        val jsonResponseRaw =
                                completion.choices.firstOrNull()?.message?.content ?: ""

                        // Clean markdown block if the LLM adds it
                        val cleanedJsonString =
                                jsonResponseRaw
                                        .removePrefix("```json")
                                        .removePrefix("```")
                                        .removeSuffix("```")
                                        .trim()

                        // 4. Parse JSON back into DTOs
                        val parsingResult = runCatching {
                                val jsonElement = jsonConfig.parseToJsonElement(cleanedJsonString)
                                val dtos: List<AgendaEventDto> =
                                        jsonConfig.decodeFromJsonElement(jsonElement)
                                dtos
                        }

                        if (parsingResult.isFailure) {
                                return Either.Left(
                                        DomainError.ExtractionFailed(
                                                "Failed to parse LLM JSON response: ${parsingResult.exceptionOrNull()?.message}"
                                        )
                                )
                        }

                        // 5. Map DTOs to Domain Entities
                        val domainEvents =
                                parsingResult.getOrThrow().map { dto ->
                                        AgendaEvent(
                                                id = UUID.randomUUID().toString(),
                                                title = dto.title,
                                                description = dto.description,
                                                startTime = LocalDateTime.parse(dto.startTime),
                                                endTime = LocalDateTime.parse(dto.endTime),
                                                sourceUrl = url,
                                                notes = ""
                                        )
                                }

                        Either.Right(domainEvents)
                } catch (e: Exception) {
                        Either.Left(
                                DomainError.ExtractionFailed(
                                        "Extraction pipeline failed unexpectedly: ${e.message}"
                                )
                        )
                }
        }
}
