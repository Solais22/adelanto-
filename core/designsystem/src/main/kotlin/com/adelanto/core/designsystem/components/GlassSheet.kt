package com.adelanto.core.designsystem.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.glass.glass
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.motion.fadeSpec
import com.adelanto.core.designsystem.motion.motionSpring
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.theme.LocalGlassSettings
import com.adelanto.core.designsystem.tokens.GlassTokens
import kotlinx.coroutines.launch

/**
 * Hoja inferior de vidrio. Colócala al final del `Box` raíz de la pantalla, fuera del
 * origen del desenfoque. Se cierra al tocar fuera, arrastrar el asa o pulsar Atrás.
 *
 * Se dibuja en la misma ventana para poder desenfocar la pantalla; así no depende de
 * `ModalBottomSheet`, que en Material 3 es API experimental.
 */
@Composable
fun GlassSheet(
    visible: Boolean,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val settings = LocalGlassSettings.current
    val chrome = LocalChromeState.current
    val currentDismiss by rememberUpdatedState(onDismiss)

    // Las vistas previas no tienen "Atrás" que atender.
    if (!LocalInspectionMode.current) {
        BackHandler(enabled = visible) { currentDismiss() }
    }
    DisposableEffect(visible, chrome) {
        if (visible) chrome?.addOverlay()
        onDispose { if (visible) chrome?.removeOverlay() }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val maxSheetHeight = maxHeight * GlassTokens.Fraction.SheetMaxHeight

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
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(
                settings.motionSpring(visibilityThreshold = IntOffset.VisibilityThreshold),
            ) { it },
            exit = slideOutVertically(
                settings.motionSpring(visibilityThreshold = IntOffset.VisibilityThreshold),
            ) { it },
        ) {
            val offset = remember { Animatable(0f) }
            val scope = rememberCoroutineScope()
            val threshold = with(LocalDensity.current) { GlassTokens.Size.SheetDismissDrag.toPx() }
            LaunchedEffect(visible) { if (visible) offset.snapTo(0f) }

            Column(
                modifier = Modifier
                    .widthIn(max = GlassTokens.Size.MaxContentWidth)
                    .fillMaxWidth()
                    .graphicsLayer { translationY = offset.value }
                    .glass(
                        shape = RoundedCornerShape(
                            topStart = GlassTokens.Radius.Sheet,
                            topEnd = GlassTokens.Radius.Sheet,
                        ),
                        elevation = GlassElevation.Floating,
                        tint = palette.sheet.copy(alpha = GlassTokens.Alpha.SheetTint),
                    )
                    // Evita que un toque en la hoja llegue al velo.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .semantics {
                        paneTitle = title
                        dismiss {
                            currentDismiss()
                            true
                        }
                    }
                    .heightIn(max = maxSheetHeight)
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                scope.launch { offset.snapTo((offset.value + delta).coerceAtLeast(0f)) }
                            },
                            onDragStopped = {
                                if (offset.value > threshold) {
                                    currentDismiss()
                                } else {
                                    offset.animateTo(0f, settings.motionSpring())
                                }
                            },
                        )
                        .padding(horizontal = GlassTokens.Space.L, vertical = GlassTokens.Space.S),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
                ) {
                    Box(
                        Modifier
                            .size(
                                GlassTokens.Size.SheetHandleWidth,
                                GlassTokens.Size.SheetHandleHeight,
                            )
                            .background(palette.contentTertiary, CircleShape),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(GlassTokens.Space.M),
                    verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
                    content = content,
                )
            }
        }
    }
}

@LightDarkPreviews
@Composable
private fun GlassSheetPreview() = GlassPreview {
    GlassSheet(
        visible = true,
        title = "Opciones",
        onDismiss = {},
        modifier = Modifier.height(GlassTokens.Size.PreviewHeight),
    ) {
        SheetAction(icon = AdelantoIcons.Edit, label = "Cambiar nombre", onClick = {})
    }
}
