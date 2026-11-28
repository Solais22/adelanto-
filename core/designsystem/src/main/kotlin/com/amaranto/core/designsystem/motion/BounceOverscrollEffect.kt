package com.amaranto.core.designsystem.motion

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import com.amaranto.core.designsystem.tokens.MotionTokens
import kotlin.math.abs
import kotlin.math.max
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Rebote en los bordes: al arrastrar más allá del final el contenido cede como una
 * banda elástica y al soltar vuelve con un resorte. La velocidad sobrante de un
 * lanzamiento alimenta ese resorte.
 *
 * `OverscrollEffect` es API pública y no experimental de Compose Foundation. Se activa
 * proporcionando [BounceOverscrollFactory] en `LocalOverscrollFactory` (lo hace el tema),
 * y entonces lo usan LazyColumn, LazyRow, las cuadrículas y verticalScroll.
 */
class BounceOverscrollEffect(
    private val speed: Float,
    private val signal: BounceSignal,
) : OverscrollEffect {

    private var offsetX by mutableFloatStateOf(0f)
    private var offsetY by mutableFloatStateOf(0f)
    private var size = IntSize.Zero

    internal val offset: Offset get() = Offset(offsetX, offsetY)

    /** Fracción 0–1 del estiramiento actual en el eje vertical. */
    internal val verticalStretch: Float
        get() = if (size.height == 0) 0f else (abs(offsetY) / size.height).coerceAtMost(1f)

    override val isInProgress: Boolean get() = offsetX != 0f || offsetY != 0f

    override val node: DelegatableNode = BounceNode(this)

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        val fromUser = source == NestedScrollSource.UserInput
        var back = Offset.Zero
        if (fromUser && isInProgress) {
            // El dedo regresa: primero se deshace el estiramiento.
            val x = RubberBand.release(offsetX, delta.x, size.width.toFloat())
            val y = RubberBand.release(offsetY, delta.y, size.height.toFloat())
            update(x.displacement, y.displacement)
            back = Offset(x.consumed, y.consumed)
        }
        val remaining = delta - back
        val scrolled = performScroll(remaining)
        if (!fromUser) return back + scrolled

        val leftover = remaining - scrolled
        val pullX = if (abs(leftover.x) > NoiseThreshold) leftover.x else 0f
        val pullY = if (abs(leftover.y) > NoiseThreshold) leftover.y else 0f
        update(
            RubberBand.pull(offsetX, pullX, size.width.toFloat()),
            RubberBand.pull(offsetY, pullY, size.height.toFloat()),
        )
        return back + scrolled + Offset(pullX, pullY)
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        if (isInProgress) {
            val towardsContent = velocity.x * offsetX < 0f || velocity.y * offsetY < 0f
            if (towardsContent) {
                coroutineScope {
                    launch { springBack(Velocity.Zero) }
                    performFling(velocity)
                }
            } else {
                performFling(Velocity.Zero)
                springBack(velocity)
            }
        } else {
            val consumed = performFling(velocity)
            springBack(velocity - consumed)
        }
    }

    internal fun updateSize(width: Int, height: Int) {
        size = IntSize(width, height)
    }

    internal fun reset() = update(0f, 0f)

    private suspend fun springBack(velocity: Velocity) {
        coroutineScope {
            launch { springAxis(offsetX, velocity.x, size.width.toFloat()) { update(it, offsetY) } }
            launch { springAxis(offsetY, velocity.y, size.height.toFloat()) { update(offsetX, it) } }
        }
    }

    private suspend fun springAxis(
        start: Float,
        velocity: Float,
        dimension: Float,
        onValue: (Float) -> Unit,
    ) {
        if (start == 0f && abs(velocity) < MinFlingVelocity) return
        animate(
            initialValue = start,
            targetValue = 0f,
            initialVelocity = velocity * RubberBand.slope(start, dimension),
            animationSpec = spring(
                dampingRatio = MotionTokens.BounceDamping,
                stiffness = MotionMath.stiffness(MotionTokens.StiffnessMediumLow, speed),
                visibilityThreshold = NoiseThreshold,
            ),
        ) { value, _ -> onValue(value) }
    }

    private fun update(x: Float, y: Float) {
        offsetX = x
        offsetY = y
        val horizontal = if (size.width == 0) 0f else abs(x) / size.width
        val vertical = if (size.height == 0) 0f else abs(y) / size.height
        signal.intensity = (max(horizontal, vertical) * SignalGain).coerceAtMost(1f)
    }

    private companion object {
        /** Por debajo de medio píxel no hay movimiento visible. */
        const val NoiseThreshold = 0.5f
        const val MinFlingVelocity = 50f
        /** Un estiramiento del 12,5 % del contenedor ya ilumina el borde al máximo. */
        const val SignalGain = 8f
    }
}
