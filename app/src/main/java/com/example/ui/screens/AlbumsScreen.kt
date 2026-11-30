package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AlbumWithCover
import com.example.ui.components.CreateAlbumDialog
import com.example.ui.components.SheikahCornerBrackets
import com.example.ui.components.SheikahEyeEmblem
import com.example.ui.components.SheikahRawImage
import com.example.ui.theme.SheikahAmber
import com.example.ui.theme.SheikahAmberContainer
import com.example.ui.theme.SheikahBackgroundDeep
import com.example.ui.theme.SheikahBorder
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahCyanContainer
import com.example.ui.theme.SheikahDanger
import com.example.ui.theme.SheikahDangerContainer
import com.example.ui.theme.SheikahSurface
import com.example.ui.theme.SheikahSurfaceElevated
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary
import com.example.ui.viewmodel.GalleryUiState

@Composable
fun AlbumsScreen(
    state: GalleryUiState,
    adaptiveColumnsOffset: Int,
    onOpenAlbum: (Long) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenTrash: () -> Unit,
    onCreateAlbum: (String, String) -> Unit,
    onRenameAlbum: (Long, String, String) -> Unit,
    onDeleteCustomAlbum: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var albumToEdit by remember { mutableStateOf<AlbumWithCover?>(null) }
    var albumToDelete by remember { mutableStateOf<AlbumWithCover?>(null) }

    val columns = (2 + adaptiveColumnsOffset).coerceIn(2, 4)

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Álbumes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SheikahTextPrimary
                )
                Text(
                    text = "${state.albums.size} carpetas en la tableta",
                    style = MaterialTheme.typography.labelSmall,
                    color = SheikahTextSecondary
                )
            }
            FilledTonalButton(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SheikahCyanContainer,
                    contentColor = SheikahCyan
                ),
                modifier = Modifier.testTag("create_album_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nuevo álbum")
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("albums_grid")
        ) {
            // Classic Google Gallery smart shortcuts row (Favoritas + Papelera)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmartCollectionCard(
                        title = "Favoritas",
                        count = state.favoritePhotos.size,
                        icon = Icons.Filled.Star,
                        accentColor = SheikahAmber,
                        containerTint = SheikahAmberContainer,
                        onClick = onOpenFavorites,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_favorites_card")
                    )
                    SmartCollectionCard(
                        title = "Papelera",
                        count = state.trashedPhotos.size,
                        icon = Icons.Filled.DeleteOutline,
                        accentColor = SheikahDanger,
                        containerTint = SheikahDangerContainer,
                        onClick = onOpenTrash,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_trash_card")
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Colecciones de la Tableta",
                    style = MaterialTheme.typography.titleMedium,
                    color = SheikahTextSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(state.albums, key = { it.id }) { album ->
                AlbumCard(
                    album = album,
                    onClick = { onOpenAlbum(album.id) },
                    onEdit = { albumToEdit = album },
                    onDelete = { albumToDelete = album }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateAlbumDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, subtitle ->
                showCreateDialog = false
                onCreateAlbum(name, subtitle)
            }
        )
    }

    albumToEdit?.let { album ->
        CreateAlbumDialog(
            initialName = album.name,
            initialSubtitle = album.subtitle,
            titleText = "Editar álbum",
            confirmLabel = "Guardar",
            onDismiss = { albumToEdit = null },
            onConfirm = { name, subtitle ->
                albumToEdit = null
                onRenameAlbum(album.id, name, subtitle)
            }
        )
    }

    albumToDelete?.let { album ->
        AlertDialog(
            onDismissRequest = { albumToDelete = null },
            containerColor = SheikahSurfaceElevated,
            title = {
                Text(
                    text = "¿Eliminar «${album.name}»?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SheikahTextPrimary
                )
            },
            text = {
                Text(
                    text = "Las fotos de este álbum no se borrarán: se moverán a Capturas del Dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SheikahTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCustomAlbum(album.id)
                        albumToDelete = null
                    }
                ) {
                    Text("Eliminar álbum", color = SheikahDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { albumToDelete = null }) {
                    Text("Cancelar", color = SheikahTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SmartCollectionCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SheikahSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SheikahBorder),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accentColor)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = SheikahTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count fotos",
                    style = MaterialTheme.typography.labelSmall,
                    color = SheikahTextSecondary
                )
            }
        }
    }
}

@Composable
private fun AlbumCard(
    album: AlbumWithCover,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("album_card_${album.id}")
    ) {
        Surface(
            color = SheikahSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SheikahBorder),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.08f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (album.coverFilePath != null || album.coverDrawableName != null) {
                    SheikahRawImage(
                        filePath = album.coverFilePath,
                        drawableName = album.coverDrawableName,
                        filterMode = album.coverFilterMode,
                        rotationDegrees = album.coverRotationDegrees,
                        contentDescription = album.name,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SheikahSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SheikahEyeEmblem(size = 36.dp, tint = SheikahCyan.copy(alpha = 0.5f))
                            Spacer(Modifier.height(6.dp))
                            Icon(
                                imageVector = Icons.Filled.Folder,
                                contentDescription = null,
                                tint = SheikahTextSecondary.copy(alpha = 0.45f)
                            )
                        }
                    }
                }

                // Subtle bottom gradient & Sheikah corners
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, SheikahBackgroundDeep.copy(alpha = 0.85f))
                            )
                        )
                )

                SheikahCornerBrackets(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    color = SheikahCyan.copy(alpha = 0.55f),
                    bracketLength = 10.dp,
                    strokeWidth = 1.5.dp
                )

                Surface(
                    color = SheikahBackgroundDeep.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SheikahCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${album.photoCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SheikahCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                if (!album.isSystemAlbum) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)) {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("album_menu_${album.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "Opciones del álbum",
                                tint = SheikahTextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = SheikahSurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("Renombrar", color = SheikahTextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Eliminar álbum", color = SheikahDanger) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = album.name,
            style = MaterialTheme.typography.titleSmall,
            color = SheikahTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        if (album.subtitle.isNotBlank()) {
            Text(
                text = album.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SheikahTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
