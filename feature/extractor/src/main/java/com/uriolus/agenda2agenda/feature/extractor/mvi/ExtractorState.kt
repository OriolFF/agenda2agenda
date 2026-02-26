package com.uriolus.agenda2agenda.feature.extractor.mvi

data class ExtractorState(
        val url: String = "",
        val isExtracting: Boolean = false,
        val error: String? = null
)
