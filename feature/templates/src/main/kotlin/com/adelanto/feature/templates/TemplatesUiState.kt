package com.adelanto.feature.templates

import com.adelanto.data.model.TemplateCategory
import com.adelanto.data.model.TemplateKind

data class TemplatesUiState(
    val category: TemplateCategory? = null,
    val query: String = "",
    val searching: Boolean = false,
    val templates: List<TemplateKind> = TemplateKind.entries,
    val documentToOpen: String? = null,
)
