package com.amaranto.core.designsystem.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.motion.fadeSpec
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.GlassTokens

/**
 * Recuadro de vidrio al centro de la pantalla, sobre un velo. Colócalo al final del `Box` raíz,
 * como [GlassSheet]. Se cierra al tocar fuera o con Atrás, salvo que [dismissible] sea falso.
 */
@Composable
fun GlassDialog(
    visible: Boolean,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val settings = LocalGlassSettings.current
    val chrome = LocalChromeState.current
    val currentDismiss by rememberUpdatedState(if (dismissible) onDismiss else ({}))

    if (!LocalInspectionMode.current) {
        BackHandler(enabled = visible) { currentDismiss() }
    }
    DisposableEffect(visible, chrome) {
        if (visible) chrome?.addOverlay()
        onDispose { if (visible) chrome?.removeOverlay() }
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(settings.fadeSpec()),
            exit = fadeOut(settings.fadeSpec()),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(GlassTokens.Colors.Shadow.copy(alpha = GlassTokens.Alpha.Scrim))
                    .pointerInput(Unit) { detectTapGestures { currentDismiss() } },
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(settings.fadeSpec()) + scaleIn(settings.motionSpring(), initialScale = DialogStartScale),
            exit = fadeOut(settings.fadeSpec()) + scaleOut(settings.motionSpring(), targetScale = DialogStartScale),
        ) {
            Column(
                modifier = Modifier
                    .padding(GlassTokens.Space.L)
                    .widthIn(max = GlassTokens.Size.DialogMaxWidth)
                    .fillMaxWidth()
                    .glass(
                        shape = RoundedCornerShape(GlassTokens.Radius.Sheet),
                        elevation = GlassElevation.Floating,
                        tint = palette.sheet.copy(alpha = GlassTokens.Alpha.SheetTint),
                    )
                    // Un toque en el recuadro no llega al velo.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .semantics {
                        paneTitle = title
                        dismiss {
                            currentDismiss()
                            true
                        }
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(GlassTokens.Space.L),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
                content = content,
            )
        }
    }
}

private const val DialogStartScale = 0.92f

@LightDarkPreviews
@Composable
private fun GlassDialogPreview() = GlassPreview {
    GlassDialog(visible = true, title = "Aviso", onDismiss = {}) {
        GlassButton(label = "Entendido", onClick = {}, primary = true)
    }
}
