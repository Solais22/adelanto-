package com.adelanto.core.designsystem.components

import androidx.compose.foundation.shape.RoundedCornerShape
import com.adelanto.core.designsystem.tokens.GlassTokens

/**
 * Forma de la tarjeta [index] dentro de un grupo de [count]: la primera y la última
 * llevan radio grande por fuera; las uniones, radio pequeño.
 */
fun groupShape(index: Int, count: Int): RoundedCornerShape {
    val top = if (index == 0) GlassTokens.Radius.GroupOuter else GlassTokens.Radius.GroupInner
    val bottom = if (index == count - 1) GlassTokens.Radius.GroupOuter else GlassTokens.Radius.GroupInner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
