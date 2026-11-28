package com.adelanto.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.adelanto.core.designsystem.theme.AdelantoTheme
import com.adelanto.core.designsystem.theme.GlassSettings
import com.adelanto.core.designsystem.theme.GlassThemeMode
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Vista previa de un componente en claro y en oscuro. */
@Preview(name = "Claro", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class LightDarkPreviews

/** Envoltorio de las vistas previas: tema que sigue el modo y fondo de la app. */
@Composable
fun GlassPreview(content: @Composable () -> Unit) {
    AdelantoTheme(GlassSettings(themeMode = GlassThemeMode.System)) {
        Box {
            GlassBackground(Modifier.matchParentSize())
            Box(Modifier.padding(GlassTokens.Space.M)) { content() }
        }
    }
}
