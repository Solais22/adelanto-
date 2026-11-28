package com.amaranto.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.amaranto.core.designsystem.components.DocumentTint
import com.amaranto.core.designsystem.components.ThumbnailLayout
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.data.model.DocumentColor
import com.amaranto.data.model.TemplateKind

val DocumentColor.tint: DocumentTint
    get() = when (this) {
        DocumentColor.Blue -> DocumentTint.Blue
        DocumentColor.Orange -> DocumentTint.Orange
        DocumentColor.Green -> DocumentTint.Green
        DocumentColor.Violet -> DocumentTint.Violet
        DocumentColor.Pink -> DocumentTint.Pink
    }

val TemplateKind.layout: ThumbnailLayout
    get() = when (this) {
        TemplateKind.Blank -> ThumbnailLayout.Blank
        TemplateKind.Letter -> ThumbnailLayout.Letter
        TemplateKind.Resume -> ThumbnailLayout.SideBar
        TemplateKind.Report -> ThumbnailLayout.Report
        TemplateKind.Essay, TemplateKind.Planning -> ThumbnailLayout.Text
    }

val TemplateKind.icon: ImageVector
    get() = when (this) {
        TemplateKind.Blank -> AmarantoIcons.Document
        TemplateKind.Letter -> AmarantoIcons.Mail
        TemplateKind.Resume -> AmarantoIcons.Person
        TemplateKind.Report -> AmarantoIcons.Chart
        TemplateKind.Essay -> AmarantoIcons.Edit
        TemplateKind.Planning -> AmarantoIcons.Logs
    }
