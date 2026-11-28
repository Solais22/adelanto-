package com.adelanto.feature.templates

import com.adelanto.data.documents.searchableText
import com.adelanto.data.model.TemplateCategory
import com.adelanto.data.model.TemplateKind

/**
 * Plantillas de la galería. [category] nula significa "Todas"; la búsqueda ignora
 * mayúsculas y acentos.
 */
fun templatesFor(category: TemplateCategory?, query: String): List<TemplateKind> {
    val needle = searchableText(query.trim())
    return TemplateKind.entries.filter { template ->
        (category == null || template.category == category) &&
            (needle.isEmpty() || needle in searchableText(template.title))
    }
}
