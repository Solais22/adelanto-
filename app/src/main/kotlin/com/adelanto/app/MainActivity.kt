package com.adelanto.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adelanto.core.designsystem.theme.AdelantoTheme
import com.adelanto.core.designsystem.theme.isDarkTheme
import com.adelanto.core.ui.toGlassSettings
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val state = uiState ?: return@setContent
            val settings = state.appearance.toGlassSettings()

            // Los iconos de las barras del sistema siguen al tema de la app, no al del sistema.
            val dark = isDarkTheme(settings.themeMode)
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            AdelantoTheme(settings) {
                AdelantoApp(
                    lastDocument = state.lastDocument,
                    onDocumentOpened = viewModel::onDocumentOpened,
                )
            }
        }
    }
}
