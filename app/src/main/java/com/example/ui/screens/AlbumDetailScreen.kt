package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.AlbumWithCover
import com.example.data.PhotoEntity
import com.example.ui.components.AlbumPickerDialog
import com.example.ui.components.CreateAlbumDialog
import com.example.ui.components.PhotoGridTile
import com.example.ui.components.SheikahEmptyState
import com.example.ui.theme.SheikahAmber
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahDanger
import com.example.ui.theme.SheikahEmerald
import com.example.ui.theme.SheikahSurfaceElevated
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary

enum class AlbumCollectionType {
    ALBUM, FAVORITES, TRASH
}

@Composable
fun AlbumDetailScreen(
    title: String,
    subtitle: String,
    collectionType: AlbumCollectionType,
    photos: List<PhotoEntity>,
    allAlbums: List<AlbumWithCover>,
    selectedPhotoIds: Set<Long>,
    gridColumns: Int,
    onBack: () -> Unit,
    onOpenPhoto: (PhotoEntity) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onImportHere: (() -> Unit)?,
    onShareSelected: () -> Unit,
    onFavoriteSelected: () -> Unit,
    onMoveSelectedToAlbum: (Long, String) -> Unit,
    onCreateAlbum: (String, String) -> Unit,
    onTrashSelected: () -> Unit,
    onRestoreSelected: () -> Unit,
    onDeletePermanentlySelected: () -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showCreateAlbum by remember { mutableStateOf(false) }
    var showEmptyTrashConfirm by remember { mutableStateOf(false) }

    val isSelectionMode = selectedPhotoIds.isNotEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (isSelectionMode) {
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
                        IconButton(onClick = onClearSelection) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancelar selección", tint = SheikahTextPrimary)
                        }
                        Text(
                            text = "${selectedPhotoIds.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = SheikahCyan,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onSelectAll) {
                            Icon(Icons.Filled.SelectAll, contentDescription = "Seleccionar todo", tint = SheikahTextPrimary)
                        }
                        if (collectionType == AlbumCollectionType.TRASH) {
                            IconButton(
                                onClick = onRestoreSelected,
                                modifier = Modifier.testTag("restore_selected_button")
                            ) {
                                Icon(Icons.Filled.RestoreFromTrash, contentDescription = "Restaurar", tint = SheikahEmerald)
                            }
                            IconButton(
                                onClick = onDeletePermanentlySelected,
                                modifier = Modifier.testTag("delete_forever_selected_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = "Eliminar para siempre", tint = SheikahDanger)
                            }
                        } else {
                            IconButton(onClick = onFavoriteSelected) {
                                Icon(Icons.Filled.Star, contentDescription = "Favoritas", tint = SheikahAmber)
                            }
                            IconButton(onClick = { showAlbumPicker = true }) {
                                Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Mover a álbum", tint = SheikahTextPrimary)
                            }
                            IconButton(onClick = onShareSelected) {
                                Icon(Icons.Filled.Share, contentDescription = "Compartir", tint = SheikahCyan)
                            }
                            IconButton(onClick = onTrashSelected) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Mover a papelera", tint = SheikahDanger)
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("album_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = SheikahTextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SheikahTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (subtitle.isNotBlank()) "$subtitle • ${photos.size} fotos" else "${photos.size} fotos",
                            style = MaterialTheme.typography.labelSmall,
                            color = SheikahTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (collectionType == AlbumCollectionType.TRASH && photos.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showEmptyTrashConfirm = true },
                            border = BorderStroke(1.dp, SheikahDanger.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SheikahDanger),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("empty_trash_button")
                        ) {
                            Text("Vaciar")
                        }
                    } else if (onImportHere != null) {
                        IconButton(
                            onClick = onImportHere,
                            modifier = Modifier.testTag("album_import_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Importar fotos en este álbum",
                                tint = SheikahCyan
                            )
                        }
                    }
                }
            }

            if (photos.isEmpty()) {
                val emptyTitle = when (collectionType) {
                    AlbumCollectionType.TRASH -> "La papelera está vacía"
                    AlbumCollectionType.FAVORITES -> "Sin favoritas guardadas"
                    AlbumCollectionType.ALBUM -> "Álbum vacío"
                }
                val emptySub = when (collectionType) {
                    AlbumCollectionType.TRASH -> "Las fotos que elimines aparecerán aquí antes de borrarse definitivamente."
                    AlbumCollectionType.FAVORITES -> "Marca tus fotos preferidas con la estrella para acceder rápido."
                    AlbumCollectionType.ALBUM -> "Importa fotos nuevas o mueve capturas existentes a este álbum."
                }
                SheikahEmptyState(
                    title = emptyTitle,
                    subtitle = emptySub,
                    actionLabel = if (onImportHere != null && collectionType == AlbumCollectionType.ALBUM) "Importar aquí" else null,
                    onAction = onImportHere,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("album_detail_grid")
                ) {
                    items(photos, key = { it.id }) { photo ->
                        PhotoGridTile(
                            photo = photo,
                            isSelectionMode = isSelectionMode,
                            isSelected = photo.id in selectedPhotoIds,
                            onClick = {
                                if (isSelectionMode) {
                                    onToggleSelection(photo.id)
                                } else {
                                    onOpenPhoto(photo)
                                }
                            },
                            onLongClick = { onToggleSelection(photo.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAlbumPicker) {
        AlbumPickerDialog(
            albums = allAlbums,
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
            onConfirm = { name, sub ->
                showCreateAlbum = false
                onCreateAlbum(name, sub)
            }
        )
    }

    if (showEmptyTrashConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashConfirm = false },
            containerColor = SheikahSurfaceElevated,
            title = {
                Text(
                    text = "¿Vaciar papelera?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SheikahTextPrimary
                )
            },
            text = {
                Text(
                    text = "Se eliminarán definitivamente ${photos.size} fotos. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SheikahTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEmptyTrashConfirm = false
                        onEmptyTrash()
                    }
                ) {
                    Text("Vaciar", color = SheikahDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashConfirm = false }) {
                    Text("Cancelar", color = SheikahTextSecondary)
                }
            }
        )
    }
}
