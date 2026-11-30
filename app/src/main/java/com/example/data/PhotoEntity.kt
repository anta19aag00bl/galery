package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SheikahFilterMode(val id: String, val label: String) {
    NORMAL("NORMAL", "Natural"),
    STASIS("STASIS", "Estasis"),
    BOMB("BOMB", "Módulo"),
    CRYONIS("CRYONIS", "Témpano"),
    MAGNESIS("MAGNESIS", "Imán"),
    MONOCHROME("MONOCHROME", "Reliquia");

    companion object {
        fun fromId(id: String): SheikahFilterMode =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String? = null,
    val drawableName: String? = null,
    val albumId: Long = 1L,
    val category: String = "Captura",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val isTrashed: Boolean = false,
    val filterMode: String = SheikahFilterMode.NORMAL.id,
    val rotationDegrees: Int = 0,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val sizeBytes: Long = 0L,
    val takenAtMillis: Long = System.currentTimeMillis()
)
