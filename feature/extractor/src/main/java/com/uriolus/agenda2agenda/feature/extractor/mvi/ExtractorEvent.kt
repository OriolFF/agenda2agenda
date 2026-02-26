package com.uriolus.agenda2agenda.feature.extractor.mvi

sealed interface ExtractorEvent {
    data class ExtractionSuccess(val urlPrefixOrId: String) : ExtractorEvent
    data class ShowError(val msg: String) : ExtractorEvent
}
