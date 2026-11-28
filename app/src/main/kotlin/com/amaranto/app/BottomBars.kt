package com.amaranto.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import com.amaranto.core.designsystem.components.GlassBottomNav
import com.amaranto.core.designsystem.components.GlassMiniBar
import com.amaranto.core.designsystem.motion.LocalScreenVisibilityScope
import com.amaranto.core.designsystem.motion.documentSharedKey
import com.amaranto.core.designsystem.motion.fadeSpec
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.motion.sharedDocument
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.ui.MainDestination
import com.amaranto.core.ui.MainNavItems
import com.amaranto.core.ui.tint
import com.amaranto.data.model.DocumentSummary

internal const val MiniBarOrigin = "mini-barra"

/** Mini barra "Continuar editando" (si hay [miniDocument]) y barra de navegación. */
@Composable
internal fun BottomBars(
    visible: Boolean,
    selected: MainDestination,
    miniDocument: DocumentSummary?,
    onSelect: (MainDestination) -> Unit,
    onContinue: (documentId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = LocalGlassSettings.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(
            settings.motionSpring(visibilityThreshold = IntOffset.VisibilityThreshold),
        ) { it } + fadeIn(settings.fadeSpec()),
        exit = slideOutVertically(
            settings.motionSpring(visibilityThreshold = IntOffset.VisibilityThreshold),
        ) { it } + fadeOut(settings.fadeSpec()),
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .widthIn(max = GlassTokens.Size.MaxContentWidth)
                .fillMaxWidth()
                .padding(
                    start = GlassTokens.Space.M,
                    end = GlassTokens.Space.M,
                    bottom = GlassTokens.Space.S,
                ),
            verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
        ) {
            if (miniDocument != null) {
                CompositionLocalProvider(LocalScreenVisibilityScope provides this@AnimatedVisibility) {
                    GlassMiniBar(
                        title = miniDocument.title,
                        tint = miniDocument.color.tint,
                        onClick = { onContinue(miniDocument.id) },
                        modifier = Modifier.sharedDocument(
                            documentSharedKey(MiniBarOrigin, miniDocument.id),
                        ),
                    )
                }
            }
            GlassBottomNav(
                items = MainNavItems,
                selectedIndex = selected.ordinal,
                onSelect = { onSelect(MainDestination.entries[it]) },
            )
        }
    }
}
