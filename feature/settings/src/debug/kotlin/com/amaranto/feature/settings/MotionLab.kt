package com.amaranto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amaranto.core.designsystem.components.GlassBottomNav
import com.amaranto.core.designsystem.components.GlassCard
import com.amaranto.core.designsystem.components.GlassChip
import com.amaranto.core.designsystem.components.GlassScaffold
import com.amaranto.core.designsystem.components.ToggleRow
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.ui.MainNavItems

private const val ListItems = 20
private const val ChipItems = 12
private const val SheetLines = 30

/** Laboratorio de movimiento. Solo existe en la compilación de depuración. */
fun motionLabScreen(): (@Composable (onBack: () -> Unit) -> Unit)? = { onBack -> MotionLabScreen(onBack) }

@Composable
private fun MotionLabScreen(
    onBack: () -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var chip by rememberSaveable { mutableIntStateOf(0) }

    GlassScaffold(
        title = "Laboratorio",
        navigationIcon = { BackButton(onBack) },
    ) {
        val current = appearance ?: return@GlassScaffold
        item(key = "rebote") {
            GlassCard {
                ToggleRow(
                    title = "Rebote al desplazar",
                    checked = current.bounce,
                    onCheckedChange = { value -> viewModel.save { it.copy(bounce = value) } },
                )
            }
        }
        item(key = "rotulo-pildora") { SectionLabel("Píldora de la barra inferior") }
        item(key = "pildora") {
            GlassBottomNav(items = MainNavItems, selectedIndex = tab, onSelect = { tab = it })
        }
        item(key = "rotulo-velocidad") { SectionLabel("Velocidad") }
        item(key = "velocidad") {
            SpeedCard(
                percent = current.animationSpeedPercent,
                onChange = { value -> viewModel.preview { it.copy(animationSpeedPercent = value) } },
                onChangeFinished = { viewModel.save() },
            )
        }
        item(key = "rotulo-transparencia") { SectionLabel("Transparencia") }
        item(key = "transparencia") {
            TransparencyCard(
                percent = current.transparencyPercent,
                onChange = { value -> viewModel.preview { it.copy(transparencyPercent = value) } },
                onChangeFinished = { viewModel.save() },
            )
        }
        item(key = "rotulo-fila") { SectionLabel("Rebote horizontal (LazyRow)") }
        item(key = "fila") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S)) {
                items(ChipItems) { index ->
                    GlassChip(
                        label = "Elemento ${index + 1}",
                        selected = index == chip,
                        onClick = { chip = index },
                    )
                }
            }
        }
        item(key = "rotulo-lista") { SectionLabel("Rebote en lista (LazyColumn)") }
        item(key = "lista") {
            GlassCard(Modifier.fillMaxWidth()) {
                LazyColumn(Modifier.height(GlassTokens.Size.FeaturedMinHeight)) {
                    items(ListItems) { index -> LabLine("Fila ${index + 1}") }
                }
            }
        }
        item(key = "rotulo-hoja") { SectionLabel("Rebote con desplazamiento vertical") }
        item(key = "hoja") {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(GlassTokens.Size.FeaturedMinHeight)
                        .verticalScroll(rememberScrollState()),
                ) {
                    repeat(SheetLines) { index -> LabLine("Línea ${index + 1} del documento") }
                }
            }
        }
    }
}

@Composable
private fun LabLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.height(GlassTokens.Size.Touch),
    )
}
