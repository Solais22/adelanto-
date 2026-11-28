package com.adelanto.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.VisibilityThreshold
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adelanto.core.designsystem.components.GlassChip
import com.adelanto.core.designsystem.components.GlassIconButton
import com.adelanto.core.designsystem.components.GlassScaffold
import com.adelanto.core.designsystem.components.GlassSearchField
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.motion.fadeSpec
import com.adelanto.core.designsystem.motion.motionSpring
import com.adelanto.core.designsystem.motion.staggeredAppear
import com.adelanto.core.designsystem.theme.LocalGlassSettings
import com.adelanto.core.designsystem.tokens.GlassTokens
import com.adelanto.core.ui.CreateDocumentSheet
import com.adelanto.core.ui.DocumentListRow
import com.adelanto.data.format.DateLabels
import java.time.ZoneId

private const val LibraryOrigin = "biblioteca"

@Composable
fun LibraryScreen(
    onOpenDocument: (id: String, origin: String) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = LocalGlassSettings.current
    var creating by rememberSaveable { mutableStateOf(false) }
    val zone = ZoneId.systemDefault()

    // El campo manda: cada cambio de texto se envía al ViewModel.
    val search = remember { TextFieldState(state.query) }
    LaunchedEffect(search) {
        snapshotFlow { search.text.toString() }.collect(viewModel::onQueryChange)
    }

    LaunchedEffect(state.documentToOpen) {
        state.documentToOpen?.let { id ->
            viewModel.onDocumentOpened()
            onOpenDocument(id, LibraryOrigin)
        }
    }

    GlassScaffold(
        title = "Mis documentos",
        actions = {
            GlassIconButton(
                icon = if (state.searching) AdelantoIcons.Close else AdelantoIcons.Search,
                description = if (state.searching) "Cerrar búsqueda" else "Buscar",
                onClick = {
                    search.clearText()
                    viewModel.onToggleSearch()
                },
            )
            GlassIconButton(
                icon = AdelantoIcons.Plus,
                description = "Nuevo documento",
                onClick = { creating = true },
            )
        },
        overlay = {
            UndoBar(
                visible = state.trashedId != null,
                onUndo = viewModel::undoTrash,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
            DocumentMenuSheet(
                document = state.selected,
                onDismiss = { viewModel.onSelect(null) },
                onRename = viewModel::rename,
                onDuplicate = viewModel::duplicate,
                onFavorite = viewModel::setFavorite,
                onTrash = viewModel::moveToTrash,
            )
            CreateDocumentSheet(
                visible = creating,
                onDismiss = { creating = false },
                onCreate = { template ->
                    creating = false
                    viewModel.create(template)
                },
            )
        },
    ) {
        if (state.searching) {
            item(key = "buscador") {
                GlassSearchField(state = search)
            }
        }
        item(key = "filtros") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S)) {
                items(LibraryFilter.entries, key = { it.name }) { filter ->
                    GlassChip(
                        label = filter.label,
                        selected = filter == state.filter,
                        onClick = { viewModel.onFilterChange(filter) },
                    )
                }
            }
        }
        item(key = "crear") { CreateCard(onClick = { creating = true }) }
        if (state.documents.isEmpty()) {
            item(key = "vacio") {
                Text(
                    text = if (state.query.isBlank()) {
                        "No hay documentos en esta lista."
                    } else {
                        "No hay documentos que coincidan."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        itemsIndexed(state.documents, key = { _, document -> document.id }) { index, document ->
            DocumentListRow(
                document = document,
                subtitle = "${DateLabels.pages(document.pageCount)} · " +
                    DateLabels.day(document.updatedAt, state.now, zone),
                origin = LibraryOrigin,
                onOpen = { onOpenDocument(document.id, LibraryOrigin) },
                onMenu = { viewModel.onSelect(document.id) },
                modifier = Modifier
                    .animateItem(
                        fadeInSpec = settings.fadeSpec(),
                        placementSpec = settings.motionSpring(
                            visibilityThreshold = IntOffset.VisibilityThreshold,
                        ),
                        fadeOutSpec = settings.fadeSpec(),
                    )
                    .staggeredAppear(index),
            )
        }
    }
}
