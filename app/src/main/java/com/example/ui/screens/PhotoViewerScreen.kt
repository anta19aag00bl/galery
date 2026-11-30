package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AlbumWithCover
import com.example.data.PhotoEntity
import com.example.data.SheikahFilterMode
import com.example.ui.components.AlbumPickerDialog
import com.example.ui.components.CreateAlbumDialog
import com.example.ui.components.SheikahCornerBrackets
import com.example.ui.components.SheikahEyeEmblem
import com.example.ui.components.SheikahPhotoImage
import com.example.ui.components.sheikahTextFieldColors
import com.example.ui.theme.SheikahAmber
import com.example.ui.theme.SheikahBackgroundDeep
import com.example.ui.theme.SheikahBorder
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahCyanContainer
import com.example.ui.theme.SheikahDanger
import com.example.ui.theme.SheikahEmerald
import com.example.ui.theme.SheikahSurface
import com.example.ui.theme.SheikahSurfaceElevated
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoViewerScreen(
    photos: List<PhotoEntity>,
    initialPhotoId: Long,
    albums: List<AlbumWithCover>,
    isTrashView: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (PhotoEntity) -> Unit,
    onShare: (PhotoEntity) -> Unit,
    onUpdateFilterMode: (Long, SheikahFilterMode) -> Unit,
    onRotate90: (PhotoEntity) -> Unit,
    onMoveToAlbum: (Long, Long, String) -> Unit,
    onCreateAlbum: (String, String) -> Unit,
    onTrashPhoto: (Long) -> Unit,
    onRestorePhoto: (Long) -> Unit,
    onDeleteForever: (PhotoEntity) -> Unit,
    onUpdateMetadata: (Long, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (photos.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val startIndex = remember(initialPhotoId, photos.size) {
        photos.indexOfFirst { it.id == initialPhotoId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { photos.size }
    )

    var showChrome by remember { mutableStateOf(true) }
    var showRuneFilterStrip by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showAlbumPicker by remember { mutableStateOf(false) }
    var showCreateAlbum by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val currentPhoto = photos.getOrNull(pagerState.currentPage) ?: photos.first()
    val dateText = remember(currentPhoto.takenAtMillis) {
        SimpleDateFormat("d MMM yyyy · HH:mm", Locale("es", "ES"))
            .format(Date(currentPhoto.takenAtMillis))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            key = { index -> photos[index].id },
            modifier = Modifier
                .fillMaxSize()
                .testTag("photo_viewer_pager")
        ) { page ->
            val photo = photos[page]
            ZoomablePhotoPage(
                photo = photo,
                onTap = { showChrome = !showChrome }
            )
        }

        // Subtle Sheikah Slate HUD frame brackets when chrome is visible
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top scrim + bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    SheikahBackgroundDeep.copy(alpha = 0.92f),
                                    SheikahBackgroundDeep.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("viewer_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver a la galería",
                                tint = SheikahTextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentPhoto.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = SheikahTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = SheikahTextSecondary
                            )
                        }
                        if (!isTrashView) {
                            IconButton(
                                onClick = { onToggleFavorite(currentPhoto) },
                                modifier = Modifier.testTag("viewer_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (currentPhoto.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (currentPhoto.isFavorite) "Quitar de favoritas" else "Marcar favorita",
                                    tint = if (currentPhoto.isFavorite) SheikahAmber else SheikahTextPrimary
                                )
                            }
                        }
                        IconButton(
                            onClick = { showInfoSheet = true },
                            modifier = Modifier.testTag("viewer_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Detalles de la foto",
                                tint = SheikahCyan
                            )
                        }
                    }
                }

                // Bottom scrim + Rune filter strip + Google Gallery action bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SheikahBackgroundDeep.copy(alpha = 0.72f),
                                    SheikahBackgroundDeep.copy(alpha = 0.96f)
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .padding(top = 18.dp, bottom = 10.dp)
                ) {
                    AnimatedVisibility(visible = showRuneFilterStrip && !isTrashView) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Módulos de Filtro Sheikah",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SheikahCyan
                                )
                                TextButton(
                                    onClick = { onRotate90(currentPhoto) },
                                    modifier = Modifier.testTag("viewer_rotate_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                        contentDescription = "Rotar 90 grados",
                                        tint = SheikahAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Rotar 90°", color = SheikahAmber)
                                }
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(SheikahFilterMode.entries) { mode ->
                                    val selected = currentPhoto.filterMode == mode.id
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onUpdateFilterMode(currentPhoto.id, mode) }
                                            .padding(2.dp)
                                            .testTag("rune_filter_${mode.id.lowercase()}")
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) SheikahCyan else SheikahBorder
                                            ),
                                            modifier = Modifier.size(60.dp)
                                        ) {
                                            Box {
                                                SheikahPhotoImage(
                                                    photo = currentPhoto.copy(filterMode = mode.id),
                                                    contentDescription = mode.label,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                if (selected) {
                                                    SheikahCornerBrackets(
                                                        modifier = Modifier.fillMaxSize(),
                                                        color = SheikahCyan,
                                                        bracketLength = 8.dp,
                                                        strokeWidth = 1.5.dp
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) SheikahCyan else SheikahTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Classic Google Gallery Bottom Action Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isTrashView) {
                            ViewerActionItem(
                                icon = Icons.Filled.RestoreFromTrash,
                                label = "Restaurar",
                                tint = SheikahEmerald,
                                onClick = {
                                    onRestorePhoto(currentPhoto.id)
                                    if (photos.size == 1) onBack()
                                },
                                testTag = "viewer_restore_button"
                            )
                            ViewerActionItem(
                                icon = Icons.Filled.DeleteOutline,
                                label = "Borrar",
                                tint = SheikahDanger,
                                onClick = { showDeleteConfirm = true },
                                testTag = "viewer_delete_forever_button"
                            )
                        } else {
                            ViewerActionItem(
                                icon = Icons.Filled.Share,
                                label = "Compartir",
                                tint = SheikahTextPrimary,
                                onClick = { onShare(currentPhoto) },
                                testTag = "viewer_share_button"
                            )
                            ViewerActionItem(
                                icon = Icons.Filled.AutoAwesome,
                                label = "Filtros",
                                tint = if (showRuneFilterStrip) SheikahCyan else SheikahTextPrimary,
                                onClick = { showRuneFilterStrip = !showRuneFilterStrip },
                                testTag = "viewer_filters_button"
                            )
                            ViewerActionItem(
                                icon = Icons.AutoMirrored.Filled.DriveFileMove,
                                label = "Álbum",
                                tint = SheikahTextPrimary,
                                onClick = { showAlbumPicker = true },
                                testTag = "viewer_move_album_button"
                            )
                            ViewerActionItem(
                                icon = Icons.Filled.DeleteOutline,
                                label = "Eliminar",
                                tint = SheikahDanger,
                                onClick = { showDeleteConfirm = true },
                                testTag = "viewer_delete_button"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showInfoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInfoSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SheikahSurfaceElevated,
            contentWindowInsets = { WindowInsets(0) }
        ) {
            SheikahScannerDetailsSheet(
                photo = currentPhoto,
                albumName = albums.firstOrNull { it.id == currentPhoto.albumId }?.name ?: "Capturas",
                dateText = dateText,
                onSaveMetadata = { title, notes, category ->
                    onUpdateMetadata(currentPhoto.id, title, notes, category)
                    showInfoSheet = false
                }
            )
        }
    }

    if (showAlbumPicker) {
        AlbumPickerDialog(
            albums = albums,
            onDismiss = { showAlbumPicker = false },
            onSelectAlbum = { album ->
                showAlbumPicker = false
                onMoveToAlbum(currentPhoto.id, album.id, album.name)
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

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = SheikahSurfaceElevated,
            title = {
                Text(
                    text = if (isTrashView) "¿Eliminar definitivamente?" else "¿Mover a la papelera?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SheikahTextPrimary
                )
            },
            text = {
                Text(
                    text = if (isTrashView) {
                        "Esta foto se borrará de forma permanente de la Tableta Sheikah."
                    } else {
                        "Podrás restaurarla más tarde desde Álbumes > Papelera."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SheikahTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        if (isTrashView) {
                            onDeleteForever(currentPhoto)
                        } else {
                            onTrashPhoto(currentPhoto.id)
                        }
                        if (photos.size == 1) onBack()
                    }
                ) {
                    Text(
                        text = if (isTrashView) "Borrar" else "Mover a papelera",
                        color = SheikahDanger
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", color = SheikahTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ZoomablePhotoPage(
    photo: PhotoEntity,
    onTap: () -> Unit
) {
    var scale by remember(photo.id) { mutableFloatStateOf(1f) }
    var offset by remember(photo.id) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(photo.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.4f
                        }
                    }
                )
            }
            .pointerInput(photo.id) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                            scale = nextScale
                            offset = if (nextScale > 1.01f) offset + panChange else Offset.Zero
                            event.changes.forEach { it.consume() }
                        } else if (pressedCount == 1 && scale > 1.01f) {
                            val panChange = event.calculatePan()
                            if (panChange != Offset.Zero) {
                                offset += panChange
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        SheikahPhotoImage(
            photo = photo,
            contentDescription = photo.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        )
    }
}

@Composable
private fun ViewerActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}

@Composable
private fun SheikahScannerDetailsSheet(
    photo: PhotoEntity,
    albumName: String,
    dateText: String,
    onSaveMetadata: (title: String, notes: String, category: String) -> Unit
) {
    var title by remember(photo.id) { mutableStateOf(photo.title) }
    var notes by remember(photo.id) { mutableStateOf(photo.notes) }
    var category by remember(photo.id) { mutableStateOf(photo.category) }

    val categories = listOf("Recuerdo", "Santuario", "Paisaje", "Captura", "Retrato")
    val sizeFormatted = remember(photo.sizeBytes) {
        val kb = photo.sizeBytes / 1024.0
        if (kb >= 1024.0) String.format(Locale.US, "%.2f MB", kb / 1024.0)
        else String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SheikahCyanContainer),
                contentAlignment = Alignment.Center
            ) {
                SheikahEyeEmblem(size = 20.dp, tint = SheikahCyan)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Análisis de Tableta Sheikah",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SheikahTextPrimary
                )
                Text(
                    text = "Registro técnico y notas de campo",
                    style = MaterialTheme.typography.labelSmall,
                    color = SheikahCyan
                )
            }
        }

        HorizontalDivider(color = SheikahBorder)

        Surface(
            color = SheikahSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SheikahBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DetailRow(label = "Fecha", value = dateText)
                DetailRow(label = "Álbum", value = albumName)
                if (photo.widthPx > 0 && photo.heightPx > 0) {
                    DetailRow(label = "Resolución", value = "${photo.widthPx} × ${photo.heightPx} px")
                }
                DetailRow(label = "Tamaño", value = sizeFormatted)
                DetailRow(
                    label = "Filtro",
                    value = SheikahFilterMode.fromId(photo.filterMode).label
                )
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título de la captura") },
            singleLine = true,
            colors = sheikahTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Etiqueta de Compendio",
            style = MaterialTheme.typography.labelMedium,
            color = SheikahTextSecondary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                val selected = category.equals(cat, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { category = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SheikahSurface,
                        labelColor = SheikahTextSecondary,
                        selectedContainerColor = SheikahCyanContainer,
                        selectedLabelColor = SheikahCyan
                    )
                )
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notas de campo") },
            minLines = 2,
            maxLines = 4,
            colors = sheikahTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onSaveMetadata(title, notes, category) },
            colors = ButtonDefaults.buttonColors(
                containerColor = SheikahCyan,
                contentColor = SheikahBackgroundDeep
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("save_photo_metadata_button")
        ) {
            Text("Guardar cambios")
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SheikahTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = SheikahTextPrimary
        )
    }
}
