package com.amaranto.data.model

enum class TemplateCategory(val label: String) {
    Letters("Cartas"),
    Academic("Académico"),
    Work("Trabajo"),
}

/** Plantillas incluidas. [shortTitle] es el nombre breve de los accesos de Inicio. */
enum class TemplateKind(
    val title: String,
    val shortTitle: String,
    val pageCount: Int,
    val color: DocumentColor,
    val category: TemplateCategory?,
) {
    Blank("En blanco", "En blanco", 1, DocumentColor.Violet, null),
    Letter("Carta formal", "Carta", 1, DocumentColor.Violet, TemplateCategory.Letters),
    Resume("Currículum", "Currículum", 2, DocumentColor.Pink, TemplateCategory.Work),
    Report("Informe", "Informe", 3, DocumentColor.Blue, TemplateCategory.Work),
    Essay("Ensayo", "Ensayo", 2, DocumentColor.Green, TemplateCategory.Academic),
    Planning("Planeación", "Planeación", 2, DocumentColor.Orange, TemplateCategory.Academic),
}
