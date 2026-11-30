package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewComfy
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PhotoEntity
import com.example.ui.components.AlbumPickerDialog
import com.example.ui.components.CreateAlbumDialog
import com.example.ui.components.PhotoGridTile
import com.example.ui.components.SheikahEmptyState
import com.example.ui.components.SheikahEyeEmblem
import com.example.ui.components.sheikahTextFieldColors
import com.example.ui.theme.SheikahAmber
import com.example.ui.theme.SheikahBackgroundDeep
import com.example.ui.theme.SheikahBorder
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahCyanContainer
import com.example.ui.theme.SheikahSurface
import com.example.ui.theme.SheikahSurfaceElevated
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary
import com.example.ui.viewmodel.GalleryCategoryFilter
import com.example.ui.viewmodel.GalleryUiState

@Composable
fun PhotosScreen(
    state: GalleryUiState,
    adaptiveColumnsOffset: Int,
    onOpenPhoto: (PhotoEntity) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onSetCategory: (GalleryCategoryFilter) -> Unit,
    onSetSearchActive: (Boolean) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onToggleGridDensity: () -> Unit,
    onImportPhotosClick: () -> Unit,
    onShareSelected: () -> Unit,
    onFavoriteSelected: (Boolean) -> Unit,
    onMoveSelectedToAlbum: (Long, String) -> Unit,
    onCreateAlbum: (String, String) -> Unit,
    onTrashSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showCreateAlbum by remember { mutableStateOf(false) }

    val totalColumns = (state.gridColumns + adaptiveColumnsOffset).coerceIn(3, 6)

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: switches smoothly between normal Sheikah header and Google Gallery multi-select action bar
            if (state.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = state.selectedPhotoIds.size,
                    onClearSelection = onClearSelection,
                    onSelectAll = onSelectAll,
                    onFavorite = { onFavoriteSelected(true) },
                    onMove = { showAlbumPicker = true },
                    onShare = onShareSelected,
                    onDelete = onTrashSelected
                )
            } else {
                PhotosHeaderBar(
                    totalCount = state.allPhotos.size,
                    isSearchActive = state.isSearchActive,
                    gridColumns = state.gridColumns,
                    onToggleSearch = { onSetSearchActive(!state.isSearchActive) },
                    onToggleGridDensity = onToggleGridDensity
                )
            }

            AnimatedVisibility(visible = state.isSearchActive && !state.isSelectionMode) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSetSearchQuery,
                    placeholder = { Text("Buscar por título, nota o etiqueta…") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = SheikahCyan)
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSetSearchQuery("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda", tint = SheikahTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = sheikahTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("photos_search_input")
                )
            }

            if (state.isImporting) {
                LinearProgressIndicator(
                    color = SheikahCyan,
                    trackColor = SheikahSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Google Gallery-style quick category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GalleryCategoryFilter.entries) { filter ->
                    val selected = state.selectedCategory == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSetCategory(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SheikahSurface,
                            labelColor = SheikahTextSecondary,
                            selectedContainerColor = SheikahCyanContainer,
                            selectedLabelColor = SheikahCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SheikahBorder,
                            selectedBorderColor = SheikahCyan
                        ),
                        modifier = Modifier.testTag("category_chip_${filter.name.lowercase()}")
                    )
                }
            }

            if (state.filteredPhotos.isEmpty()) {
                val isFavorites = state.selectedCategory == GalleryCategoryFilter.FAVORITES
                SheikahEmptyState(
                    title = if (isFavorites) "Sin favoritas aún" else "Sin capturas visibles",
                    subtitle = if (isFavorites) {
                        "Toca la estrella dorada en cualquier foto para guardarla aquí."
                    } else {
                        "Importa fotos desde tu dispositivo o ajusta los filtros de búsqueda."
                    },
                    actionLabel = if (state.searchQuery.isNotEmpty() || state.selectedCategory != GalleryCategoryFilter.ALL) {
                        "Ver todas las fotos"
                    } else {
                        "Importar fotos"
                    },
                    onAction = {
                        if (state.searchQuery.isNotEmpty() || state.selectedCategory != GalleryCategoryFilter.ALL) {
                            onSetSearchQuery("")
                            onSetCategory(GalleryCategoryFilter.ALL)
                        } else {
                            onImportPhotosClick()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(totalColumns),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("photos_grid")
                ) {
                    state.groupedPhotos.forEach { group ->
                        item(
                            key = "header_${group.dateLabel}",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = group.dateLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SheikahTextPrimary
                                )
                                Text(
                                    text = "${group.photos.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SheikahCyan.copy(alpha = 0.8f)
                                )
                            }
                        }

                        items(
                            items = group.photos,
                            key = { it.id }
                        ) { photo ->
                            PhotoGridTile(
                                photo = photo,
                                isSelectionMode = state.isSelectionMode,
                                isSelected = photo.id in state.selectedPhotoIds,
                                onClick = {
                                    if (state.isSelectionMode) {
                                        onToggleSelection(photo.id)
                                    } else {
                                        onOpenPhoto(photo)
                                    }
                                },
                                onLongClick = {
                                    onToggleSelection(photo.id)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (!state.isSelectionMode) {
            FloatingActionButton(
                onClick = onImportPhotosClick,
                containerColor = SheikahCyan,
                contentColor = SheikahBackgroundDeep,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("import_photos_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddAPhoto,
                        contentDescription = "Importar fotos"
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Importar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showAlbumPicker) {
        AlbumPickerDialog(
            albums = state.albums,
            onDismiss = { showAlbumPicker = false },
            onSelectAlbum = { album ->
                showAlbumPicker = false
                onMoveSelectedToAlbum(album.id, album.name)
            },
            onCreateNewAlbumClick = {
                showAlbumPicker = false
                showCreateAlbum = true
            }
        )
    }

    if (showCreateAlbum) {
        CreateAlbumDialog(
            onDismiss = { showCreateAlbum = false },
            onConfirm = { name, subtitle ->
                showCreateAlbum = false
                onCreateAlbum(name, subtitle)
            }
        )
    }
}

@Composable
private fun PhotosHeaderBar(
    totalCount: Int,
    isSearchActive: Boolean,
    gridColumns: Int,
    onToggleSearch: () -> Unit,
    onToggleGridDensity: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = SheikahSurfaceElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SheikahCyan.copy(alpha = 0.45f)),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SheikahEyeEmblem(size = 24.dp, tint = SheikahCyan)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Galería Sheikah",
                style = MaterialTheme.typography.headlineSmall,
                color = SheikahTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$totalCount capturas registradas",
                style = MaterialTheme.typography.labelSmall,
                color = SheikahTextSecondary
            )
        }
        IconButton(
            onClick = onToggleSearch,
            modifier = Modifier.testTag("toggle_search_button")
        ) {
            Icon(
                imageVector = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                contentDescription = "Buscar fotos",
                tint = if (isSearchActive) SheikahCyan else SheikahTextPrimary
            )
        }
        IconButton(
            onClick = onToggleGridDensity,
            modifier = Modifier.testTag("toggle_grid_density_button")
        ) {
            Icon(
                imageVector = if (gridColumns == 3) Icons.Filled.ViewComfy else Icons.Filled.GridView,
                contentDescription = "Cambiar densidad de cuadrícula",
                tint = SheikahTextPrimary
            )
        }
    }
}

@Composable
private fun SelectionTopBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onFavorite: () -> Unit,
    onMove: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = SheikahSurfaceElevated,
        border = BorderStroke(1.dp, SheikahCyan.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClearSelection,
                modifier = Modifier.testTag("clear_selection_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cancelar selección", tint = SheikahTextPrimary)
            }
            Text(
                text = "$selectedCount",
                style = MaterialTheme.typography.titleLarge,
                color = SheikahCyan,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onSelectAll,
                modifier = Modifier.testTag("select_all_button")
            ) {
                Icon(Icons.Filled.SelectAll, contentDescription = "Seleccionar todo", tint = SheikahTextPrimary)
            }
            IconButton(
                onClick = onFavorite,
                modifier = Modifier.testTag("batch_favorite_button")
            ) {
                Icon(Icons.Filled.Star, contentDescription = "Marcar favoritas", tint = SheikahAmber)
            }
            IconButton(
                onClick = onMove,
                modifier = Modifier.testTag("batch_move_album_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Mover a álbum", tint = SheikahTextPrimary)
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.testTag("batch_share_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = "Compartir seleccionadas", tint = SheikahCyan)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("batch_delete_button")
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Mover a papelera", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
