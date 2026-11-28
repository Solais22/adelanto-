package com.adelanto.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.adelanto.core.designsystem.tokens.GlassTokens.Type

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight) =
    TextStyle(fontSize = size, lineHeight = line, fontWeight = weight)

/** Tipografía del sistema (Roboto). Títulos en negrita o seminegrita. */
val GlassTypography = Typography(
    displayMedium = style(Type.LargeTitle, Type.LargeTitleLine, FontWeight.Bold),
    headlineLarge = style(Type.Display, Type.DisplayLine, FontWeight.Bold),
    headlineSmall = style(Type.Headline, Type.HeadlineLine, FontWeight.Bold),
    titleLarge = style(Type.Title, Type.TitleLine, FontWeight.Bold),
    titleMedium = style(Type.Body, Type.BodyLine, FontWeight.SemiBold),
    bodyLarge = style(Type.Body, Type.BodyLine, FontWeight.Normal),
    bodyMedium = style(Type.Label, Type.LabelLine, FontWeight.Normal),
    bodySmall = style(Type.Caption, Type.CaptionLine, FontWeight.Normal),
    labelLarge = style(Type.Label, Type.LabelLine, FontWeight.SemiBold),
    labelMedium = style(Type.Caption, Type.CaptionLine, FontWeight.Medium),
    labelSmall = style(Type.Caption, Type.CaptionLine, FontWeight.SemiBold),
)
