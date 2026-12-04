package com.amaranto.feature.editor.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.GlassSlider
import com.amaranto.core.designsystem.components.GlassTextField
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.components.SheetNote
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/**
 * Editor de un color propio: tono, intensidad y brillo (y transparencia si hace falta), un
 * código hexadecimal y una vista previa con el color sobre blanco, sobre oscuro y como letra.
 * Al aceptar, el color se guarda en «Mis colores».
 */
@Composable
fun ColorEditorSheet(host: EditorHost) {
    val custom = host.ui.customColors
    val request = custom.request
    val dismiss = { custom.request = null }
    GlassSheet(
        visible = request != null,
        title = request?.title ?: "Color",
        onDismiss = dismiss,
    ) {
        if (request == null) return@GlassSheet
        // Un editor nuevo por cada petición: así parte del color con que se abrió.
        androidx.compose.runtime.key(request) { EditorBody(host, request, dismiss) }
    }
}

@Composable
private fun EditorBody(host: EditorHost, request: ColorRequest, dismiss: () -> Unit) {
    val custom = host.ui.customColors
    val start = FloatArray(3).also { android.graphics.Color.colorToHSV(request.initial, it) }
    val hue = remember { mutableIntStateOf(start[0].toInt().coerceIn(0, 359)) }
    val saturation = remember { mutableIntStateOf((start[1] * 100).toInt().coerceIn(0, 100)) }
    val brightness = remember { mutableIntStateOf((start[2] * 100).toInt().coerceIn(0, 100)) }
    val opacity = remember { mutableIntStateOf((android.graphics.Color.alpha(request.initial) * 100 / 255).coerceIn(0, 100)) }
    val hex = remember { TextFieldState(hexOf(request.initial)) }

    fun current(): Int {
        val rgb = Color.hsv(hue.intValue.toFloat(), saturation.intValue / 100f, brightness.intValue / 100f).toArgb()
        val alpha = if (request.allowAlpha) opacity.intValue * 255 / 100 else 255
        return (alpha shl 24) or (rgb and 0x00FFFFFF)
    }

    fun syncHex() {
        val text = hexOf(current()).take(6)
        if (hex.text.toString() != text) {
            hex.edit { replace(0, length, text); placeCursorAtEnd() }
        }
    }

    // Escribir un código válido mueve los deslizadores.
    LaunchedEffect(Unit) {
        snapshotFlow { hex.text.toString() }.collect { typed ->
            val parsed = parseHex(typed) ?: return@collect
            if (parsed == (current() and 0x00FFFFFF)) return@collect
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(parsed or (0xFF shl 24), hsv)
            hue.intValue = hsv[0].toInt().coerceIn(0, 359)
            saturation.intValue = (hsv[1] * 100).toInt().coerceIn(0, 100)
            brightness.intValue = (hsv[2] * 100).toInt().coerceIn(0, 100)
        }
    }

    val color = Color(current())
    Preview(color)
    SheetNote("Tono")
    GlassSlider(hue.intValue, 0..359, { hue.intValue = it; syncHex() }, "Tono", valueText = { "$it grados" })
    SheetNote("Intensidad")
    GlassSlider(saturation.intValue, 0..100, { saturation.intValue = it; syncHex() }, "Intensidad")
    SheetNote("Brillo")
    GlassSlider(brightness.intValue, 0..100, { brightness.intValue = it; syncHex() }, "Brillo")
    if (request.allowAlpha) {
        SheetNote("Opacidad (0 % es transparente)")
        GlassSlider(opacity.intValue, 0..100, { opacity.intValue = it }, "Opacidad")
    }
    SheetNote("Código de color (seis cifras hexadecimales)")
    GlassTextField(hex, "8E2A4A", leading = { Text("#", color = LocalGlassPalette.current.contentSecondary) })
    SheetAction(AmarantoIcons.Check, "Usar este color", onClick = {
        request.onPick(current())
        dismiss()
    })
    if (custom.saved.isNotEmpty()) {
        SheetAction(AmarantoIcons.Trash, "Vaciar mis colores", onClick = { custom.clear() })
    }
}

/** Tres muestras: el color solo (sobre ajedrez, por si es transparente), como letra y sobre oscuro. */
@Composable
private fun Preview(color: Color) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().height(GlassTokens.Size.ColorPreview),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(GlassTokens.Size.ColorPreview)
                .clip(RoundedCornerShape(GlassTokens.Space.M)),
        ) {
            val checker = GlassTokens.Size.Checker
            Canvas(Modifier.matchParentSize()) {
                val side = checker.toPx()
                var y = 0f
                var row = 0
                while (y < size.height) {
                    var x = 0f
                    var column = row % 2
                    while (x < size.width) {
                        drawRect(
                            if (column % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFD9D9E0),
                            Offset(x, y),
                            Size(side, side),
                        )
                        x += side
                        column++
                    }
                    y += side
                    row++
                }
            }
            Box(Modifier.matchParentSize().background(color))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(GlassTokens.Size.ColorPreview)
                .clip(RoundedCornerShape(GlassTokens.Space.M))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aa Letra", style = MaterialTheme.typography.titleMedium, color = color.copy(alpha = 1f))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(GlassTokens.Size.ColorPreview)
                .clip(RoundedCornerShape(GlassTokens.Space.M))
                .background(Color(0xFF1C1C24)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aa Letra", style = MaterialTheme.typography.titleMedium, color = color.copy(alpha = 1f))
        }
    }
    Text(
        "Se ve igual que sobre la hoja: sobre ajedrez (transparencia), sobre blanco y sobre oscuro.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.contentSecondary,
        modifier = Modifier.padding(top = GlassTokens.Space.Xs),
    )
}

private fun Modifier.matchParentSize(): Modifier = this.fillMaxWidth().height(GlassTokens.Size.ColorPreview)

private fun hexOf(argb: Int): String = "%06X".format(argb and 0x00FFFFFF)

private fun parseHex(text: String): Int? {
    val clean = text.trim().removePrefix("#")
    if (clean.length != 6) return null
    return clean.toIntOrNull(16)
}
