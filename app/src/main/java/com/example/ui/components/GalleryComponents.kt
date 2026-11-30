package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AlbumWithCover
import com.example.data.PhotoEntity
import com.example.data.SheikahFilterMode
import com.example.ui.theme.SheikahAmber
import com.example.ui.theme.SheikahBackgroundDeep
import com.example.ui.theme.SheikahBorder
import com.example.ui.theme.SheikahCyan
import com.example.ui.theme.SheikahCyanContainer
import com.example.ui.theme.SheikahSurface
import com.example.ui.theme.SheikahSurfaceElevated
import com.example.ui.theme.SheikahTextPrimary
import com.example.ui.theme.SheikahTextSecondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoGridTile(
    photo: PhotoEntity,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.87f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 450f),
        label = "tile_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) SheikahCyan else SheikahBorder.copy(alpha = 0.45f),
        label = "tile_border"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(SheikahSurface)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .testTag("photo_tile_${photo.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(if (isSelected) 10.dp else 4.dp))
                .border(
                    width = if (isSelected) 2.dp else 0.75.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(if (isSelected) 10.dp else 4.dp)
                )
        ) {
            SheikahPhotoImage(
                photo = photo,
                contentDescription = photo.title,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom subtle vignette for badges
            if (photo.isFavorite || photo.filterMode != SheikahFilterMode.NORMAL.id) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SheikahBackgroundDeep.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
            }

            if (isSelected) {
                SheikahCornerBrackets(
                    modifier = Modifier.fillMaxSize(),
                    color = SheikahCyan,
                    bracketLength = 12.dp,
                    strokeWidth = 2.dp
                )
            }
        }

        // Selection indicator (Google Gallery style top-left)
        if (isSelectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) SheikahBackgroundDeep.copy(alpha = 0.85f)
                        else SheikahBackgroundDeep.copy(alpha = 0.45f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Seleccionada" else "No seleccionada",
                    tint = if (isSelected) SheikahCyan else SheikahTextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Rune filter indicator bottom-left
        if (photo.filterMode != SheikahFilterMode.NORMAL.id) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Filtro Sheikah activo",
                tint = SheikahCyan,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .size(15.dp)
            )
        }

        // Favorite Amber Star bottom-right
        if (photo.isFavorite) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Favorita",
                tint = SheikahAmber,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
fun CreateAlbumDialog(
    initialName: String = "",
    initialSubtitle: String = "",
    titleText: String = "Nuevo álbum Sheikah",
    confirmLabel: String = "Crear",
    onDismiss: () -> Unit,
    onConfirm: (name: String, subtitle: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var subtitle by remember { mutableStateOf(initialSubtitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SheikahSurfaceElevated,
        titleContentColor = SheikahTextPrimary,
        textContentColor = SheikahTextSecondary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SheikahEyeEmblem(size = 22.dp, tint = SheikahCyan)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SheikahTextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del álbum") },
                    placeholder = { Text("Ej. Bestias Divinas, Viajes…") },
                    singleLine = true,
                    colors = sheikahTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("album_name_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Descripción breve (opcional)") },
                    placeholder = { Text("Ej. Capturas de la meseta") },
                    singleLine = true,
                    colors = sheikahTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("album_subtitle_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, subtitle) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SheikahCyan,
                    contentColor = SheikahBackgroundDeep
                ),
                modifier = Modifier.testTag("confirm_create_album_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_create_album_button")
            ) {
                Text("Cancelar", color = SheikahTextSecondary)
            }
        }
    )
}

@Composable
fun AlbumPickerDialog(
    albums: List<AlbumWithCover>,
    onDismiss: () -> Unit,
    onSelectAlbum: (AlbumWithCover) -> Unit,
    onCreateNewAlbumClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SheikahSurfaceElevated,
        title = {
            Text(
                text = "Mover a álbum",
                style = MaterialTheme.typography.headlineSmall,
                color = SheikahTextPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCreateNewAlbumClick,
                    border = BorderStroke(1.dp, SheikahCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SheikahCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("picker_new_album_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Crear álbum nuevo")
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(albums, key = { it.id }) { album ->
                        Surface(
                            color = SheikahSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SheikahBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectAlbum(album) }
                                .testTag("pick_album_${album.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SheikahCyanContainer),
                                    contentAlignment = Alignment.Center
                                ) {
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
                                        Icon(
                                            imageVector = Icons.Filled.Folder,
                                            contentDescription = null,
                                            tint = SheikahCyan
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = album.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SheikahTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${album.photoCount} elementos",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SheikahTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = SheikahTextSecondary)
            }
        }
    )
}

@Composable
fun SheikahEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(SheikahSurfaceElevated)
                .border(1.5.dp, SheikahCyan.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            SheikahEyeEmblem(size = 46.dp, tint = SheikahCyan)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = SheikahTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SheikahTextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SheikahCyan,
                    contentColor = SheikahBackgroundDeep
                ),
                modifier = Modifier.testTag("empty_state_action_button")
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun sheikahTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SheikahCyan,
    unfocusedBorderColor = SheikahBorder,
    focusedLabelColor = SheikahCyan,
    unfocusedLabelColor = SheikahTextSecondary,
    cursorColor = SheikahCyan,
    focusedTextColor = SheikahTextPrimary,
    unfocusedTextColor = SheikahTextPrimary
)
