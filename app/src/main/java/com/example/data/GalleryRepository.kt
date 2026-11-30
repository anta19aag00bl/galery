package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class GalleryRepository(
    private val context: Context,
    private val dao: GalleryDao
) {
    private val seedMutex = Mutex()

    val activePhotos: Flow<List<PhotoEntity>> = dao.observeActivePhotos()
    val trashedPhotos: Flow<List<PhotoEntity>> = dao.observeTrashedPhotos()
    val favoritePhotos: Flow<List<PhotoEntity>> = dao.observeFavoritePhotos()
    val albumsWithCover: Flow<List<AlbumWithCover>> = dao.observeAlbumsWithCover()

    fun observeAlbumPhotos(albumId: Long): Flow<List<PhotoEntity>> =
        dao.observePhotosByAlbum(albumId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            if (dao.getAlbumCount() > 0) return@withLock

            val now = System.currentTimeMillis()
            val oneHour = 3_600_000L
            val oneDay = 86_400_000L

            val albumMemoriesId = dao.insertAlbum(
                AlbumEntity(
                    name = "Recuerdos de Hyrule",
                    subtitle = "Registros recuperados de la tableta",
                    isSystemAlbum = true,
                    createdAtMillis = now - 5 * oneDay
                )
            )
            val albumShrinesId = dao.insertAlbum(
                AlbumEntity(
                    name = "Santuarios y Torres",
                    subtitle = "Estructuras ancestrales Sheikah",
                    isSystemAlbum = true,
                    createdAtMillis = now - 4 * oneDay
                )
            )
            val albumCapturesId = dao.insertAlbum(
                AlbumEntity(
                    name = "Capturas del Dispositivo",
                    subtitle = "Imágenes importadas por el usuario",
                    isSystemAlbum = true,
                    createdAtMillis = now - 3 * oneDay
                )
            )

            val starterPhotos = listOf(
                PhotoEntity(
                    title = "Mirador del Valle Central",
                    drawableName = "img_hyrule_valley",
                    albumId = albumMemoriesId,
                    category = "Recuerdo",
                    notes = "Torre Sheikah activa en el horizonte al amanecer sobre las ruinas del valle.",
                    isFavorite = true,
                    widthPx = 1200,
                    heightPx = 900,
                    sizeBytes = 428_000L,
                    takenAtMillis = now - 2 * oneHour
                ),
                PhotoEntity(
                    title = "Santuario del Bosque Brumoso",
                    drawableName = "img_ancient_shrine",
                    albumId = albumShrinesId,
                    category = "Santuario",
                    notes = "Runas cian resonando en el santuario ancestral al caer el crepúsculo.",
                    isFavorite = true,
                    widthPx = 1200,
                    heightPx = 900,
                    sizeBytes = 395_000L,
                    takenAtMillis = now - oneDay - 3 * oneHour
                ),
                PhotoEntity(
                    title = "Acantilados de Akkala",
                    drawableName = "img_akkala_sunset",
                    albumId = albumMemoriesId,
                    category = "Paisaje",
                    notes = "Follaje otoñal dorado frente al mar del este durante la puesta de sol.",
                    isFavorite = false,
                    widthPx = 1200,
                    heightPx = 900,
                    sizeBytes = 462_000L,
                    takenAtMillis = now - 2 * oneDay
                ),
                PhotoEntity(
                    title = "Puente Lunar del Lago",
                    drawableName = "img_moonlit_bridge",
                    albumId = albumCapturesId,
                    category = "Paisaje",
                    notes = "Reflejo nocturno de los pilares luminosos sobre aguas tranquilas.",
                    isFavorite = false,
                    widthPx = 1200,
                    heightPx = 900,
                    sizeBytes = 410_000L,
                    takenAtMillis = now - 4 * oneDay
                )
            )
            dao.insertPhotos(starterPhotos)
        }
    }

    suspend fun importPhotos(uris: List<Uri>, targetAlbumId: Long? = null): Int =
        withContext(Dispatchers.IO) {
            if (uris.isEmpty()) return@withContext 0
            val albums = dao.getAlbumCount()
            if (albums == 0) ensureSeeded()

            val destinationAlbumId = targetAlbumId ?: 3L // Capturas del Dispositivo
            val photosDir = File(context.filesDir, "sheikah_photos").apply { mkdirs() }
            val imported = mutableListOf<PhotoEntity>()

            uris.forEachIndexed { index, uri ->
                runCatching {
                    val displayName = resolveDisplayName(uri)
                        ?: "Captura_${System.currentTimeMillis() + index}"
                    val cleanTitle = displayName.substringBeforeLast('.').ifBlank { "Captura Sheikah" }
                    val fileName = "sheikah_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
                    val outFile = File(photosDir, fileName)

                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    }

                    if (outFile.exists() && outFile.length() > 0L) {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(outFile.absolutePath, bounds)

                        imported.add(
                            PhotoEntity(
                                title = cleanTitle,
                                filePath = outFile.absolutePath,
                                albumId = destinationAlbumId,
                                category = "Captura",
                                notes = "Importada desde la galería del dispositivo.",
                                widthPx = bounds.outWidth.coerceAtLeast(0),
                                heightPx = bounds.outHeight.coerceAtLeast(0),
                                sizeBytes = outFile.length(),
                                takenAtMillis = System.currentTimeMillis() - index * 100L
                            )
                        )
                    }
                }
            }

            if (imported.isNotEmpty()) {
                dao.insertPhotos(imported)
            }
            imported.size
        }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    suspend fun createAlbum(name: String, subtitle: String = ""): Long =
        withContext(Dispatchers.IO) {
            dao.insertAlbum(
                AlbumEntity(
                    name = name.trim(),
                    subtitle = subtitle.trim().ifBlank { "Álbum personalizado" },
                    isSystemAlbum = false,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }

    suspend fun renameAlbum(albumId: Long, name: String, subtitle: String) {
        dao.updateAlbum(albumId, name.trim(), subtitle.trim())
    }

    suspend fun deleteCustomAlbum(albumId: Long) = withContext(Dispatchers.IO) {
        dao.reassignAlbumPhotos(deletedAlbumId = albumId, fallbackAlbumId = 3L)
        dao.deleteCustomAlbum(albumId)
    }

    suspend fun toggleFavorite(photo: PhotoEntity) {
        dao.setFavorite(photo.id, !photo.isFavorite)
    }

    suspend fun setFavoriteBatch(photoIds: List<Long>, favorite: Boolean) {
        if (photoIds.isNotEmpty()) dao.setFavoriteBatch(photoIds, favorite)
    }

    suspend fun moveToTrash(photoIds: List<Long>) {
        if (photoIds.isNotEmpty()) dao.setTrashedBatch(photoIds, true)
    }

    suspend fun restoreFromTrash(photoIds: List<Long>) {
        if (photoIds.isNotEmpty()) dao.setTrashedBatch(photoIds, false)
    }

    suspend fun deletePermanently(photos: List<PhotoEntity>) = withContext(Dispatchers.IO) {
        if (photos.isEmpty()) return@withContext
        photos.forEach { photo ->
            photo.filePath?.let { path ->
                runCatching { File(path).delete() }
            }
        }
        dao.deletePhotosPermanently(photos.map { it.id })
    }

    suspend fun emptyTrash(trashedPhotos: List<PhotoEntity>) = withContext(Dispatchers.IO) {
        trashedPhotos.forEach { photo ->
            photo.filePath?.let { path ->
                runCatching { File(path).delete() }
            }
        }
        dao.emptyTrash()
    }

    suspend fun moveToAlbum(photoIds: List<Long>, albumId: Long) {
        if (photoIds.isNotEmpty()) dao.movePhotosToAlbum(photoIds, albumId)
    }

    suspend fun updateFilterMode(photoId: Long, mode: SheikahFilterMode) {
        dao.updateFilterMode(photoId, mode.id)
    }

    suspend fun rotatePhoto90(photo: PhotoEntity) {
        val next = (photo.rotationDegrees + 90) % 360
        dao.updateRotation(photo.id, next)
    }

    suspend fun updatePhotoMetadata(
        photoId: Long,
        title: String,
        notes: String,
        category: String
    ) {
        dao.updateMetadata(
            photoId = photoId,
            title = title.trim().ifBlank { "Captura Sheikah" },
            notes = notes.trim(),
            category = category
        )
    }

    suspend fun buildShareIntent(photos: List<PhotoEntity>): Intent? = withContext(Dispatchers.IO) {
        if (photos.isEmpty()) return@withContext null
        val authority = "${context.packageName}.fileprovider"
        val uris = ArrayList<Uri>()
        val cacheShareDir = File(context.cacheDir, "shared_photos").apply { mkdirs() }

        photos.forEach { photo ->
            val fileUri = when {
                !photo.filePath.isNullOrBlank() -> {
                    val file = File(photo.filePath)
                    if (file.exists()) {
                        FileProvider.getUriForFile(context, authority, file)
                    } else null
                }
                !photo.drawableName.isNullOrBlank() -> {
                    val resId = resolveDrawableResId(photo.drawableName)
                    if (resId != 0) {
                        val outFile = File(cacheShareDir, "${photo.drawableName}.jpg")
                        if (!outFile.exists()) {
                            val bmp = BitmapFactory.decodeResource(context.resources, resId)
                            FileOutputStream(outFile).use { fos ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                            }
                        }
                        FileProvider.getUriForFile(context, authority, outFile)
                    } else null
                }
                else -> null
            }
            if (fileUri != null) uris.add(fileUri)
        }

        if (uris.isEmpty()) return@withContext null

        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, uris.first())
                putExtra(Intent.EXTRA_SUBJECT, photos.first().title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        Intent.createChooser(intent, "Compartir desde Galería Sheikah")
    }

    companion object {
        fun resolveDrawableResId(drawableName: String?): Int {
            return when (drawableName) {
                "img_hyrule_valley" -> R.drawable.img_hyrule_valley
                "img_ancient_shrine" -> R.drawable.img_ancient_shrine
                "img_akkala_sunset" -> R.drawable.img_akkala_sunset
                "img_moonlit_bridge" -> R.drawable.img_moonlit_bridge
                else -> 0
            }
        }
    }
}
