package com.amaranto.core.designsystem.motion

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import com.amaranto.core.designsystem.tokens.MotionTokens

/**
 * Dibuja el desplazamiento del rebote en una capa gráfica: el estado se lee dentro
 * de la capa, así que durante el gesto no se vuelve a medir ni a componer.
 */
internal class BounceNode(
    private val effect: BounceOverscrollEffect,
) : Modifier.Node(), LayoutModifierNode {

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        effect.updateSize(placeable.width, placeable.height)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val offset = effect.offset
                translationX = offset.x
                translationY = offset.y
                // Las superficies se estiran ligeramente (1,00–1,03) mientras dura el rebote.
                val stretch = (effect.verticalStretch * StretchGain).coerceAtMost(1f)
                scaleY = 1f + stretch * MotionTokens.BounceMaxContentScale
                transformOrigin = TransformOrigin(0.5f, if (offset.y >= 0f) 0f else 1f)
            }
        }
    }

    override fun onDetach() {
        effect.reset()
    }

    private companion object {
        const val StretchGain = 8f
    }
}
