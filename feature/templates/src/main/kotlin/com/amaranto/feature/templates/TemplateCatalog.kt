package com.amaranto.feature.templates

import com.amaranto.data.documents.searchableText
import com.amaranto.data.model.TemplateCategory
import com.amaranto.data.model.TemplateKind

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
