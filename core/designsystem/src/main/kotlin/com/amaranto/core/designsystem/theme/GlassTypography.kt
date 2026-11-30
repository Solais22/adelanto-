package com.amaranto.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.amaranto.core.designsystem.R
import com.amaranto.core.designsystem.tokens.GlassTokens.Type

/**
 * La letra de la interfaz (Inter) va dentro de la app. Con la del sistema, algunos teléfonos
 * con tipografía personalizada dibujaban los acentos y las negritas con otra letra o no las
 * dibujaban.
 */
val InterfaceFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight) =
    TextStyle(fontFamily = InterfaceFont, fontSize = size, lineHeight = line, fontWeight = weight)

private val Base = Typography()

/** Tipografía de la interfaz. Títulos en negrita o seminegrita. */
val GlassTypography = Typography(
    // Estos cuatro no los usa el diseño; solo cambian de letra por si un componente los pide.
    displayLarge = Base.displayLarge.copy(fontFamily = InterfaceFont),
    displaySmall = Base.displaySmall.copy(fontFamily = InterfaceFont),
    headlineMedium = Base.headlineMedium.copy(fontFamily = InterfaceFont),
    titleSmall = Base.titleSmall.copy(fontFamily = InterfaceFont),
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
