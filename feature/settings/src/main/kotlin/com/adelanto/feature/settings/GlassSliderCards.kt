package com.adelanto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.adelanto.core.designsystem.components.GlassCard
import com.adelanto.core.designsystem.components.GlassSlider
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.MotionTokens

private val TransparencyRange = 0..100
private val SpeedRange = MotionTokens.SpeedMinPercent..MotionTokens.SpeedMaxPercent

/** Tarjeta "Transparencia del vidrio" (0–100 %). */
@Composable
internal fun TransparencyCard(
    percent: Int,
    onChange: (Int) -> Unit,
    onChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Opacidad y desenfoque de barras y menús. El contraste del texto se conserva.",
            style = MaterialTheme.typography.bodyMedium,
        )
        GlassSlider(
            value = percent,
            range = TransparencyRange,
            onValueChange = onChange,
            onValueChangeFinished = onChangeFinished,
            description = "Transparencia del vidrio",
        )
        Text(
            text = "$percent %",
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Tarjeta "Velocidad de animación" (50–150 %). */
@Composable
internal fun SpeedCard(
    percent: Int,
    onChange: (Int) -> Unit,
    onChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val secondary = LocalGlassPalette.current.contentSecondary
    GlassCard(modifier = modifier.fillMaxWidth()) {
        GlassSlider(
            value = percent,
            range = SpeedRange,
            onValueChange = onChange,
            onValueChangeFinished = onChangeFinished,
            description = "Velocidad de animación",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Lenta", style = MaterialTheme.typography.bodySmall, color = secondary)
            Text("$percent %", style = MaterialTheme.typography.labelLarge)
            Text("Rápida", style = MaterialTheme.typography.bodySmall, color = secondary)
        }
    }
}
