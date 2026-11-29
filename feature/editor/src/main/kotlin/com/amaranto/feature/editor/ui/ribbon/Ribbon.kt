package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.min
import com.amaranto.core.designsystem.components.GlassChip
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.motion.fadeSpec
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.feature.editor.ui.BarButton
import com.amaranto.feature.editor.ui.EditorHost

/**
 * La cinta de herramientas: las pestañas y, debajo, el panel de la pestaña abierta. Los
 * controles de cada fila se desplazan de lado y el panel entero, hacia abajo.
 */
@Composable
fun Ribbon(
    host: EditorHost,
    zoomIndicator: Boolean,
    onZoomIndicator: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ribbon = host.ui.ribbon
    val settings = LocalGlassSettings.current
    // En una pantalla baja (apaisada) el panel no puede comerse la hoja.
    val window = LocalWindowInfo.current.containerSize
    val maxHeight = with(LocalDensity.current) {
        min(GlassTokens.Editor.RibbonMaxHeight, (window.height * GlassTokens.Fraction.RibbonMaxHeight).toDp())
    }

    Column(
        modifier = modifier
            .widthIn(max = GlassTokens.Size.MaxContentWidth)
            .fillMaxWidth()
            .padding(horizontal = GlassTokens.Space.S)
            .padding(bottom = GlassTokens.Space.S),
        verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
        ) {
            RibbonTab.entries.forEach { tab ->
                GlassChip(
                    label = tab.label,
                    selected = tab == ribbon.tab && ribbon.expanded,
                    onClick = { ribbon.select(tab) },
                )
            }
        }
        AnimatedVisibility(
            visible = ribbon.expanded,
            enter = expandVertically(
                settings.motionSpring(visibilityThreshold = IntSize.VisibilityThreshold),
            ) + fadeIn(settings.fadeSpec()),
            exit = shrinkVertically(
                settings.motionSpring(visibilityThreshold = IntSize.VisibilityThreshold),
            ) + fadeOut(settings.fadeSpec()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(GlassTokens.Radius.Card), GlassElevation.Card)
                    .padding(GlassTokens.Space.S),
            ) {
                val page = ribbon.page
                PanelHeader(
                    title = page?.title,
                    onBack = ribbon::closePage,
                    onCollapse = ribbon::collapse,
                )
                // Cada pestaña y cada subpágina empiezan arriba.
                key(ribbon.tab, page) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxHeight)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
                    ) {
                        if (page != null) {
                            PageContent(host, page)
                        } else {
                            TabContent(host, ribbon.tab, zoomIndicator, onZoomIndicator)
                        }
                    }
                }
            }
        }
    }
}

/** En una subpágina, su nombre y cómo volver; siempre, el botón que recoge el panel. */
@Composable
private fun PanelHeader(title: String?, onBack: () -> Unit, onCollapse: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (title != null) {
            BarButton(AmarantoIcons.Back, "Volver", onClick = onBack)
        }
        Text(
            text = title.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = GlassTokens.Space.S)
                .semantics { if (title != null) heading() },
        )
        BarButton(AmarantoIcons.ChevronDown, "Recoger las herramientas", onClick = onCollapse)
    }
}

@Composable
private fun TabContent(
    host: EditorHost,
    tab: RibbonTab,
    zoomIndicator: Boolean,
    onZoomIndicator: (Boolean) -> Unit,
) {
    when (tab) {
        RibbonTab.HOME -> HomeTab(host)
        RibbonTab.INSERT -> InsertTab(host)
        RibbonTab.DESIGN -> DesignTab(host)
        RibbonTab.LAYOUT -> LayoutTab(host)
        RibbonTab.REVIEW -> ReviewTab(host)
        RibbonTab.VIEW -> ViewTab(host, zoomIndicator, onZoomIndicator)
    }
}

@Composable
private fun PageContent(host: EditorHost, page: RibbonPage) {
    val done: () -> Unit = host.ui.ribbon::closePage
    when (page) {
        RibbonPage.FONT -> FontPage(host, done)
        RibbonPage.TEXT_COLOR -> TextColorPage(host, done)
        RibbonPage.HIGHLIGHT -> HighlightPage(host, done)
        RibbonPage.CELL_SHADING -> CellShadingPage(host, done)
        RibbonPage.SYMBOLS -> SymbolGrid(host)
        RibbonPage.DATE -> DatePage(host, done)
    }
}
