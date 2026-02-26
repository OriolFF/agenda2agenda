package com.uriolus.agenda2agenda.feature.extractor.mvi

sealed interface ExtractorIntent {
    data class EditUrl(val url: String) : ExtractorIntent
    data class Extract(val refresh: Boolean = false) : ExtractorIntent
    object ClearError : ExtractorIntent
}
