package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GalleryDao {

    @Query("SELECT * FROM photos WHERE isTrashed = 0 ORDER BY takenAtMillis DESC, id DESC")
    fun observeActivePhotos(): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE isTrashed = 1 ORDER BY takenAtMillis DESC, id DESC")
    fun observeTrashedPhotos(): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE isTrashed = 0 AND albumId = :albumId ORDER BY takenAtMillis DESC, id DESC")
    fun observePhotosByAlbum(albumId: Long): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE isTrashed = 0 AND isFavorite = 1 ORDER BY takenAtMillis DESC, id DESC")
    fun observeFavoritePhotos(): Flow<List<PhotoEntity>>

    @Query(
        """
        SELECT 
            a.id AS id,
            a.name AS name,
            a.subtitle AS subtitle,
            a.isSystemAlbum AS isSystemAlbum,
            a.createdAtMillis AS createdAtMillis,
            (SELECT COUNT(*) FROM photos p WHERE p.albumId = a.id AND p.isTrashed = 0) AS photoCount,
            (SELECT p.filePath FROM photos p WHERE p.albumId = a.id AND p.isTrashed = 0 ORDER BY p.takenAtMillis DESC, p.id DESC LIMIT 1) AS coverFilePath,
            (SELECT p.drawableName FROM photos p WHERE p.albumId = a.id AND p.isTrashed = 0 ORDER BY p.takenAtMillis DESC, p.id DESC LIMIT 1) AS coverDrawableName,
            (SELECT p.filterMode FROM photos p WHERE p.albumId = a.id AND p.isTrashed = 0 ORDER BY p.takenAtMillis DESC, p.id DESC LIMIT 1) AS coverFilterMode,
            (SELECT p.rotationDegrees FROM photos p WHERE p.albumId = a.id AND p.isTrashed = 0 ORDER BY p.takenAtMillis DESC, p.id DESC LIMIT 1) AS coverRotationDegrees
        FROM albums a
        ORDER BY a.isSystemAlbum DESC, a.createdAtMillis ASC
        """
    )
    fun observeAlbumsWithCover(): Flow<List<AlbumWithCover>>

    @Query("SELECT COUNT(*) FROM albums")
    suspend fun getAlbumCount(): Int

    @Query("SELECT COUNT(*) FROM photos")
    suspend fun getPhotoCount(): Int

    @Query("SELECT * FROM photos WHERE id = :id LIMIT 1")
    suspend fun getPhotoById(id: Long): PhotoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: AlbumEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AlbumEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<PhotoEntity>)

    @Query("UPDATE photos SET isFavorite = :favorite WHERE id = :photoId")
    suspend fun setFavorite(photoId: Long, favorite: Boolean)

    @Query("UPDATE photos SET isFavorite = :favorite WHERE id IN (:photoIds)")
    suspend fun setFavoriteBatch(photoIds: List<Long>, favorite: Boolean)

    @Query("UPDATE photos SET isTrashed = :trashed WHERE id IN (:photoIds)")
    suspend fun setTrashedBatch(photoIds: List<Long>, trashed: Boolean)

    @Query("UPDATE photos SET albumId = :albumId WHERE id IN (:photoIds)")
    suspend fun movePhotosToAlbum(photoIds: List<Long>, albumId: Long)

    @Query("UPDATE photos SET filterMode = :filterMode WHERE id = :photoId")
    suspend fun updateFilterMode(photoId: Long, filterMode: String)

    @Query("UPDATE photos SET rotationDegrees = :rotationDegrees WHERE id = :photoId")
    suspend fun updateRotation(photoId: Long, rotationDegrees: Int)

    @Query("UPDATE photos SET title = :title, notes = :notes, category = :category WHERE id = :photoId")
    suspend fun updateMetadata(photoId: Long, title: String, notes: String, category: String)

    @Query("DELETE FROM photos WHERE id IN (:photoIds)")
    suspend fun deletePhotosPermanently(photoIds: List<Long>)

    @Query("DELETE FROM photos WHERE isTrashed = 1")
    suspend fun emptyTrash()

    @Query("UPDATE albums SET name = :name, subtitle = :subtitle WHERE id = :albumId")
    suspend fun updateAlbum(albumId: Long, name: String, subtitle: String)

    @Query("UPDATE photos SET albumId = :fallbackAlbumId WHERE albumId = :deletedAlbumId")
    suspend fun reassignAlbumPhotos(deletedAlbumId: Long, fallbackAlbumId: Long)

    @Query("DELETE FROM albums WHERE id = :albumId AND isSystemAlbum = 0")
    suspend fun deleteCustomAlbum(albumId: Long)
}
