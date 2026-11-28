package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.glass.glass
import com.adelanto.core.designsystem.motion.pressClickable
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Tarjeta de vidrio. Si recibe [onClick] es pulsable y se anuncia como botón. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(GlassTokens.Radius.Card),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    description: String? = null,
    contentPadding: PaddingValues = PaddingValues(GlassTokens.Space.M),
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickable = if (onClick != null) {
        Modifier.pressClickable(
            onClick = onClick,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
        )
    } else {
        Modifier
    }
    val described = if (description != null) {
        Modifier.semantics { contentDescription = description }
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(clickable)
            .then(described)
            .glass(shape, GlassElevation.Card)
            .padding(contentPadding),
        content = content,
    )
}

@LightDarkPreviews
@Composable
private fun GlassCardPreview() = GlassPreview {
    GlassCard(onClick = {}) {
        Text("Informe final", style = MaterialTheme.typography.titleMedium)
        Text("12 páginas · Hoy", style = MaterialTheme.typography.bodySmall)
    }
}
