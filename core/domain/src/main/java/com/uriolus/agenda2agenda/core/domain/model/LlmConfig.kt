package com.uriolus.agenda2agenda.core.domain.model

enum class LlmProvider {
    OPENAI,
    OPENROUTER,
    CUSTOM
}

data class LlmConfig(
        val provider: LlmProvider,
        val apiKey: String,
        val modelId: String,
        val customHostUrl: String? = null // Ignored if not CUSTOM or OPENROUTER
) {
    companion object {
        val DEFAULT =
                LlmConfig(
                        provider = LlmProvider.OPENROUTER,
                        apiKey = "",
                        modelId = "openai/gpt-3.5-turbo",
                        customHostUrl = "https://openrouter.ai/api/v1/"
                )
    }
}
