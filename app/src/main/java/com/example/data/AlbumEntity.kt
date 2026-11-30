package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "albums")
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subtitle: String = "",
    val isSystemAlbum: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class AlbumWithCover(
    val id: Long,
    val name: String,
    val subtitle: String,
    val isSystemAlbum: Boolean,
    val createdAtMillis: Long,
    val photoCount: Int,
    val coverFilePath: String?,
    val coverDrawableName: String?,
    val coverFilterMode: String?,
    val coverRotationDegrees: Int?
)
