package com.adelanto.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adelanto.core.designsystem.components.GlassBackground
import com.adelanto.core.designsystem.components.GlassIconButton
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.motion.documentSharedKey
import com.adelanto.core.designsystem.motion.sharedDocument
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Proporción ancho/alto de una hoja carta (8,5 × 11 pulgadas). */
private const val LetterPageRatio = 8.5f / 11f

/**
 * Editor vacío con la transición compartida preparada. La hoja es siempre opaca para
 * que el texto se lea; el contenido editable llega en la etapa 2.2.
 */
@Composable
fun EditorScreen(
    origin: String,
    onBack: () -> Unit,
    viewModel: EditorViewModel = hiltViewModel(),
) {
    val title by viewModel.title.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        GlassBackground(Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(GlassTokens.Space.M),
                horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(AdelantoIcons.Back, "Atrás", onClick = onBack)
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = GlassTokens.Size.MaxContentWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(GlassTokens.Space.M),
            ) {
                BlankPage(
                    Modifier.sharedDocument(documentSharedKey(origin, viewModel.documentId)),
                )
            }
        }
    }
}

@Composable
private fun BlankPage(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(LetterPageRatio)
            .background(GlassTokens.Colors.Paper, RoundedCornerShape(GlassTokens.Radius.Thumbnail))
            .padding(GlassTokens.Space.Xl),
    ) {
        Text(
            text = "El editor de texto llega en la etapa 2.2.",
            style = MaterialTheme.typography.bodyLarge,
            color = GlassTokens.Colors.PaperInk,
        )
    }
}
