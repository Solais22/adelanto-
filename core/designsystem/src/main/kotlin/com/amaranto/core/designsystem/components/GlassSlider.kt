package com.amaranto.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.designsystem.tokens.MotionTokens
import kotlin.math.roundToInt

/** Fracciones del recorrido que avanza cada pulsación de las flechas del teclado. */
private const val KeyStep = 0.05f

/**
 * Deslizador de vidrio para valores enteros. [onValueChange] se llama mientras se
 * arrastra y [onValueChangeFinished] al soltar (momento de guardar).
 */
@Composable
fun GlassSlider(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    onValueChangeFinished: () -> Unit = {},
    /** Lo que se lee en voz alta como valor actual. */
    valueText: (Int) -> String = { "$it %" },
) {
    val palette = LocalGlassPalette.current
    val settings = LocalGlassSettings.current
    val currentChange by rememberUpdatedState(onValueChange)
    val currentFinished by rememberUpdatedState(onValueChangeFinished)
    var tapping by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val thumbScale = animateFloatAsState(
        targetValue = if (tapping || dragging) MotionTokens.SliderThumbPressScale else 1f,
        animationSpec = settings.motionSpring(),
        label = "pulgar",
    )

    val span = (range.last - range.first).coerceAtLeast(1)
    val fraction = ((value - range.first).toFloat() / span).coerceIn(0f, 1f)

    fun valueAt(position: Float): Int =
        (range.first + position.coerceIn(0f, 1f) * span).roundToInt()

    fun set(newValue: Int) {
        currentChange(newValue.coerceIn(range.first, range.last))
        currentFinished()
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(GlassTokens.Size.Touch)
            .semantics {
                contentDescription = description
                stateDescription = valueText(value)
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.toFloat(),
                    range = range.first.toFloat()..range.last.toFloat(),
                )
                setProgress { target ->
                    set(target.roundToInt())
                    true
                }
            }
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val step = (span * KeyStep).roundToInt().coerceAtLeast(1)
                when (event.key) {
                    Key.DirectionLeft -> {
                        set(value - step)
                        true
                    }
                    Key.DirectionRight -> {
                        set(value + step)
                        true
                    }
                    else -> false
                }
            }
            .focusable()
            .pointerInput(range) {
                val thumb = GlassTokens.Size.SliderThumb.toPx()
                fun fractionAt(x: Float) = (x - thumb / 2f) / (size.width - thumb).coerceAtLeast(1f)
                detectTapGestures(
                    onPress = {
                        tapping = true
                        tryAwaitRelease()
                        tapping = false
                    },
                    onTap = { offset ->
                        currentChange(valueAt(fractionAt(offset.x)))
                        currentFinished()
                    },
                )
            }
            .pointerInput(range) {
                val thumb = GlassTokens.Size.SliderThumb.toPx()
                fun fractionAt(x: Float) = (x - thumb / 2f) / (size.width - thumb).coerceAtLeast(1f)
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragX = offset.x
                        currentChange(valueAt(fractionAt(dragX)))
                    },
                    onDragEnd = {
                        dragging = false
                        currentFinished()
                    },
                    onDragCancel = {
                        dragging = false
                        currentFinished()
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        dragX += amount
                        currentChange(valueAt(fractionAt(dragX)))
                    },
                )
            },
    ) {
        val thumb = GlassTokens.Size.SliderThumb.toPx()
        val track = GlassTokens.Size.SliderTrack.toPx()
        val usable = (size.width - thumb).coerceAtLeast(0f)
        val centerX = thumb / 2f + usable * fraction
        val top = (size.height - track) / 2f
        val corner = CornerRadius(track / 2f)

        drawRoundRect(
            color = palette.content.copy(alpha = GlassTokens.Alpha.SliderTrack),
            topLeft = Offset(0f, top),
            size = Size(size.width, track),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = palette.accent,
            topLeft = Offset(0f, top),
            size = Size(centerX, track),
            cornerRadius = corner,
        )
        val center = Offset(centerX, size.height / 2f)
        drawCircle(
            color = palette.accent.copy(alpha = GlassTokens.Alpha.SelectedGlow),
            radius = (thumb / 2f + GlassTokens.Space.Xs.toPx()) * thumbScale.value,
            center = center,
        )
        drawCircle(GlassTokens.Colors.GlassWhite, thumb / 2f * thumbScale.value, center)
    }
}

@LightDarkPreviews
@Composable
private fun GlassSliderPreview() = GlassPreview {
    GlassSlider(value = 62, range = 0..100, onValueChange = {}, description = "Transparencia")
}
