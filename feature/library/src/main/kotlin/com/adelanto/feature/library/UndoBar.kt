package com.adelanto.feature.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.adelanto.core.designsystem.components.GlassBar
import com.adelanto.core.designsystem.components.LocalBottomBarPadding
import com.adelanto.core.designsystem.motion.fadeSpec
import com.adelanto.core.designsystem.motion.pressClickable
import com.adelanto.core.designsystem.theme.LocalGlassSettings
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Aviso "Movido a la papelera" con la opción de deshacer, encima de las barras. */
@Composable
internal fun UndoBar(visible: Boolean, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val settings = LocalGlassSettings.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                start = GlassTokens.Space.M,
                end = GlassTokens.Space.M,
                bottom = LocalBottomBarPadding.current + GlassTokens.Space.S,
            ),
        enter = fadeIn(settings.fadeSpec()),
        exit = fadeOut(settings.fadeSpec()),
    ) {
        GlassBar(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            Text(
                text = "Movido a la papelera",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = GlassTokens.Space.S),
            )
            Box(
                modifier = Modifier
                    .pressClickable(onClick = onUndo)
                    .heightIn(min = GlassTokens.Size.Touch)
                    .padding(horizontal = GlassTokens.Space.M),
                contentAlignment = Alignment.Center,
            ) {
                Text("Deshacer", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
