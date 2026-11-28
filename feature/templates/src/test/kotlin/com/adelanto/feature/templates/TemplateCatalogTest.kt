package com.adelanto.feature.templates

import com.adelanto.data.model.TemplateCategory
import com.adelanto.data.model.TemplateKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TemplateCatalogTest {

    @Test
    fun sinFiltrosEstanTodas() {
        assertEquals(TemplateKind.entries, templatesFor(null, ""))
    }

    @Test
    fun porCategoria() {
        assertEquals(listOf(TemplateKind.Letter), templatesFor(TemplateCategory.Letters, ""))
        assertEquals(
            listOf(TemplateKind.Essay, TemplateKind.Planning),
            templatesFor(TemplateCategory.Academic, ""),
        )
    }

    @Test
    fun busquedaSinAcentosCombinadaConCategoria() {
        assertEquals(listOf(TemplateKind.Resume), templatesFor(TemplateCategory.Work, "curri"))
        assertTrue(templatesFor(TemplateCategory.Letters, "informe").isEmpty())
    }
}
