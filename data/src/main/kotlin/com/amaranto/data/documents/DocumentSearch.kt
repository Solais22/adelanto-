package com.amaranto.data.documents

import com.amaranto.data.model.DocumentSummary
import java.text.Normalizer

private val CombiningMarks = Regex("\\p{Mn}+")

/** Texto en minúsculas y sin acentos, para comparar "curriculum" con "Currículum". */
fun searchableText(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(CombiningMarks, "")
        .lowercase()

/** Documentos cuyo nombre contiene la búsqueda; una búsqueda vacía devuelve todos. */
fun List<DocumentSummary>.matching(query: String): List<DocumentSummary> {
    val needle = searchableText(query.trim())
    if (needle.isEmpty()) return this
    return filter { needle in searchableText(it.title) }
}
