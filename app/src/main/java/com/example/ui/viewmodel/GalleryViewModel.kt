package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlbumWithCover
import com.example.data.GalleryDatabase
import com.example.data.GalleryRepository
import com.example.data.PhotoEntity
import com.example.data.SheikahFilterMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class GalleryCategoryFilter(val label: String) {
    ALL("Todas"),
    FAVORITES("Favoritas"),
    MEMORIES("Recuerdos"),
    SHRINES("Santuarios"),
    CAPTURES("Capturas")
}

data class PhotoDateGroup(
    val dateLabel: String,
    val photos: List<PhotoEntity>
)

data class GalleryUiState(
    val allPhotos: List<PhotoEntity> = emptyList(),
    val filteredPhotos: List<PhotoEntity> = emptyList(),
    val groupedPhotos: List<PhotoDateGroup> = emptyList(),
    val albums: List<AlbumWithCover> = emptyList(),
    val favoritePhotos: List<PhotoEntity> = emptyList(),
    val trashedPhotos: List<PhotoEntity> = emptyList(),
    val selectedCategory: GalleryCategoryFilter = GalleryCategoryFilter.ALL,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedPhotoIds: Set<Long> = emptySet(),
    val gridColumns: Int = 3,
    val isImporting: Boolean = false
) {
    val isSelectionMode: Boolean get() = selectedPhotoIds.isNotEmpty()
}

sealed interface GalleryEvent {
    data class ShowMessage(val message: String) : GalleryEvent
    data class LaunchShare(val intent: Intent) : GalleryEvent
}

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GalleryDatabase.getInstance(application)
    private val repository = GalleryRepository(application, database.galleryDao())

    private val selectedCategory = MutableStateFlow(GalleryCategoryFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val isSearchActive = MutableStateFlow(false)
    private val selectedPhotoIds = MutableStateFlow<Set<Long>>(emptySet())
    private val gridColumns = MutableStateFlow(3)
    private val isImporting = MutableStateFlow(false)

    private val _events = MutableSharedFlow<GalleryEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private data class FilterControls(
        val category: GalleryCategoryFilter,
        val query: String,
        val searchActive: Boolean,
        val selectedIds: Set<Long>,
        val columns: Int,
        val importing: Boolean
    )

    private val controlsFlow = combine(
        selectedCategory,
        searchQuery,
        isSearchActive,
        selectedPhotoIds,
        gridColumns
    ) { category, query, active, selected, cols ->
        FilterControls(
            category = category,
            query = query,
            searchActive = active,
            selectedIds = selected,
            columns = cols,
            importing = false
        )
    }.combine(isImporting) { controls, importing ->
        controls.copy(importing = importing)
    }

    val uiState: StateFlow<GalleryUiState> = combine(
        repository.activePhotos,
        repository.albumsWithCover,
        repository.favoritePhotos,
        repository.trashedPhotos,
        controlsFlow
    ) { active, albums, favorites, trashed, controls ->
        val filtered = active.filter { photo ->
            val matchesCategory = when (controls.category) {
                GalleryCategoryFilter.ALL -> true
                GalleryCategoryFilter.FAVORITES -> photo.isFavorite
                GalleryCategoryFilter.MEMORIES -> photo.category.equals("Recuerdo", ignoreCase = true)
                GalleryCategoryFilter.SHRINES -> photo.category.equals("Santuario", ignoreCase = true)
                GalleryCategoryFilter.CAPTURES -> photo.category.equals("Captura", ignoreCase = true)
            }
            val q = controls.query.trim()
            val matchesQuery = if (q.isEmpty()) true else {
                photo.title.contains(q, ignoreCase = true) ||
                    photo.notes.contains(q, ignoreCase = true) ||
                    photo.category.contains(q, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }

        GalleryUiState(
            allPhotos = active,
            filteredPhotos = filtered,
            groupedPhotos = groupPhotosByDate(filtered),
            albums = albums,
            favoritePhotos = favorites,
            trashedPhotos = trashed,
            selectedCategory = controls.category,
            searchQuery = controls.query,
            isSearchActive = controls.searchActive,
            selectedPhotoIds = controls.selectedIds,
            gridColumns = controls.columns,
            isImporting = controls.importing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GalleryUiState()
    )

    fun observeAlbumPhotos(albumId: Long): Flow<List<PhotoEntity>> =
        repository.observeAlbumPhotos(albumId)

    fun setCategoryFilter(filter: GalleryCategoryFilter) {
        selectedCategory.value = filter
    }

    fun setSearchActive(active: Boolean) {
        isSearchActive.value = active
        if (!active) searchQuery.value = ""
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleGridDensity() {
        gridColumns.update { current -> if (current == 3) 4 else 3 }
    }

    fun toggleSelection(photoId: Long) {
        selectedPhotoIds.update { current ->
            if (photoId in current) current - photoId else current + photoId
        }
    }

    fun selectAll(photos: List<PhotoEntity>) {
        selectedPhotoIds.value = photos.map { it.id }.toSet()
    }

    fun clearSelection() {
        selectedPhotoIds.value = emptySet()
    }

    fun importFromPicker(uris: List<Uri>, targetAlbumId: Long? = null) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            isImporting.value = true
            val count = repository.importPhotos(uris, targetAlbumId)
            isImporting.value = false
            if (count > 0) {
                val msg = if (count == 1) "1 foto registrada en la tableta" else "$count fotos registradas en la tableta"
                _events.emit(GalleryEvent.ShowMessage(msg))
            } else {
                _events.emit(GalleryEvent.ShowMessage("No se pudieron importar las imágenes seleccionadas"))
            }
        }
    }

    fun toggleFavorite(photo: PhotoEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(photo)
        }
    }

    fun favoriteSelected(favorite: Boolean) {
        val ids = selectedPhotoIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.setFavoriteBatch(ids, favorite)
            selectedPhotoIds.value = emptySet()
            _events.emit(
                GalleryEvent.ShowMessage(
                    if (favorite) "Marcadas como favoritas" else "Quitadas de favoritas"
                )
            )
        }
    }

    fun moveSelectedToAlbum(albumId: Long, albumName: String) {
        val ids = selectedPhotoIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.moveToAlbum(ids, albumId)
            selectedPhotoIds.value = emptySet()
            _events.emit(GalleryEvent.ShowMessage("Movidas a «$albumName»"))
        }
    }

    fun moveSinglePhotoToAlbum(photoId: Long, albumId: Long, albumName: String) {
        viewModelScope.launch {
            repository.moveToAlbum(listOf(photoId), albumId)
            _events.emit(GalleryEvent.ShowMessage("Movida a «$albumName»"))
        }
    }

    fun trashSelected() {
        val ids = selectedPhotoIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.moveToTrash(ids)
            selectedPhotoIds.value = emptySet()
            _events.emit(
                GalleryEvent.ShowMessage(
                    if (ids.size == 1) "1 foto movida a la papelera" else "${ids.size} fotos movidas a la papelera"
                )
            )
        }
    }

    fun trashPhoto(photoId: Long) {
        viewModelScope.launch {
            repository.moveToTrash(listOf(photoId))
            _events.emit(GalleryEvent.ShowMessage("Foto movida a la papelera"))
        }
    }

    fun restorePhotos(photoIds: List<Long>) {
        if (photoIds.isEmpty()) return
        viewModelScope.launch {
            repository.restoreFromTrash(photoIds)
            selectedPhotoIds.value = emptySet()
            _events.emit(GalleryEvent.ShowMessage("Fotos restauradas a la galería"))
        }
    }

    fun deletePermanently(photos: List<PhotoEntity>) {
        if (photos.isEmpty()) return
        viewModelScope.launch {
            repository.deletePermanently(photos)
            selectedPhotoIds.value = emptySet()
            _events.emit(GalleryEvent.ShowMessage("Eliminadas definitivamente"))
        }
    }

    fun emptyTrash() {
        val currentTrashed = uiState.value.trashedPhotos
        if (currentTrashed.isEmpty()) return
        viewModelScope.launch {
            repository.emptyTrash(currentTrashed)
            _events.emit(GalleryEvent.ShowMessage("Papelera vaciada"))
        }
    }

    fun createAlbum(name: String, subtitle: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createAlbum(name, subtitle)
            _events.emit(GalleryEvent.ShowMessage("Álbum «${name.trim()}» creado"))
        }
    }

    fun renameAlbum(albumId: Long, name: String, subtitle: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.renameAlbum(albumId, name, subtitle)
            _events.emit(GalleryEvent.ShowMessage("Álbum actualizado"))
        }
    }

    fun deleteCustomAlbum(albumId: Long) {
        viewModelScope.launch {
            repository.deleteCustomAlbum(albumId)
            _events.emit(GalleryEvent.ShowMessage("Álbum eliminado; sus fotos siguen en Capturas"))
        }
    }

    fun updateFilterMode(photoId: Long, mode: SheikahFilterMode) {
        viewModelScope.launch {
            repository.updateFilterMode(photoId, mode)
        }
    }

    fun rotatePhoto90(photo: PhotoEntity) {
        viewModelScope.launch {
            repository.rotatePhoto90(photo)
        }
    }

    fun updatePhotoMetadata(photoId: Long, title: String, notes: String, category: String) {
        viewModelScope.launch {
            repository.updatePhotoMetadata(photoId, title, notes, category)
            _events.emit(GalleryEvent.ShowMessage("Registro actualizado"))
        }
    }

    fun shareSelected(pool: List<PhotoEntity>) {
        val ids = selectedPhotoIds.value
        val targets = pool.filter { it.id in ids }
        if (targets.isEmpty()) return
        sharePhotos(targets)
        selectedPhotoIds.value = emptySet()
    }

    fun sharePhotos(photos: List<PhotoEntity>) {
        if (photos.isEmpty()) return
        viewModelScope.launch {
            val intent = repository.buildShareIntent(photos)
            if (intent != null) {
                _events.emit(GalleryEvent.LaunchShare(intent))
            } else {
                _events.emit(GalleryEvent.ShowMessage("No se pudo preparar la imagen para compartir"))
            }
        }
    }

    private fun groupPhotosByDate(photos: List<PhotoEntity>): List<PhotoDateGroup> {
        if (photos.isEmpty()) return emptyList()
        val localeEs = Locale("es", "ES")
        val dayFormat = SimpleDateFormat("d 'de' MMMM", localeEs)
        val yearFormat = SimpleDateFormat("d 'de' MMM yyyy", localeEs)

        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val currentYear = todayCal.get(Calendar.YEAR)

        val grouped = LinkedHashMap<String, MutableList<PhotoEntity>>()
        val itemCal = Calendar.getInstance()

        for (photo in photos) {
            itemCal.timeInMillis = photo.takenAtMillis
            val label = when {
                isSameDay(itemCal, todayCal) -> "Hoy"
                isSameDay(itemCal, yesterdayCal) -> "Ayer"
                itemCal.get(Calendar.YEAR) == currentYear ->
                    dayFormat.format(Date(photo.takenAtMillis)).replaceFirstChar { it.uppercase(localeEs) }
                else ->
                    yearFormat.format(Date(photo.takenAtMillis)).replaceFirstChar { it.uppercase(localeEs) }
            }
            grouped.getOrPut(label) { mutableListOf() }.add(photo)
        }

        return grouped.entries.map { PhotoDateGroup(it.key, it.value) }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
