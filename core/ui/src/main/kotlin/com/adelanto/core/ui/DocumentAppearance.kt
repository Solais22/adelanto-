package com.adelanto.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.adelanto.core.designsystem.components.DocumentTint
import com.adelanto.core.designsystem.components.ThumbnailLayout
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.data.model.DocumentColor
import com.adelanto.data.model.TemplateKind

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
        TemplateKind.Blank -> AdelantoIcons.Document
        TemplateKind.Letter -> AdelantoIcons.Mail
        TemplateKind.Resume -> AdelantoIcons.Person
        TemplateKind.Report -> AdelantoIcons.Chart
        TemplateKind.Essay -> AdelantoIcons.Edit
        TemplateKind.Planning -> AdelantoIcons.Logs
    }
