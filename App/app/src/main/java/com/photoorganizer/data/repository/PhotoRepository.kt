package com.photoorganizer.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import androidx.room.withTransaction
import com.photoorganizer.data.database.PhotoOrganizerDatabase
import com.photoorganizer.model.FolderEntity
import com.photoorganizer.model.PhotoEntity
import com.photoorganizer.model.PhotoTagCrossRef
import com.photoorganizer.model.TagEntity
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.io.IOException
import java.util.UUID

class PhotoRepository internal constructor(
    private val context: Context,
    private val database: PhotoOrganizerDatabase
) {
    private val folderDao = database.folderDao()
    private val photoDao = database.photoDao()
    private val tagDao = database.tagDao()

    fun observeFolders(): Flow<List<FolderEntity>> = folderDao.getAllFolders()
    fun observePhotos(): Flow<List<PhotoEntity>> = photoDao.getAllPhotos()
    fun observeTags(): Flow<List<TagEntity>> = tagDao.getAllTags()

    suspend fun ensureSystemFolder(): FolderEntity {
        val systemFolders = folderDao.getSystemFolders()
        if (systemFolders.isNotEmpty()) {
            return systemFolders.first()
        }

        val folder = FolderEntity(
            name = "Uncategorized",
            parentId = null,
            isSystem = true
        )
        val id = folderDao.insertFolder(folder)
        return folderDao.getFolderById(id) ?: folder
    }

    suspend fun createFolder(name: String, parentId: Long? = null): FolderEntity? {
        val normalized = name.trim()
        if (normalized.isEmpty()) return null

        val folder = FolderEntity(
            name = normalized,
            parentId = parentId,
            isSystem = false
        )
        val id = folderDao.insertFolder(folder)
        return folderDao.getFolderById(id)
    }

    suspend fun renameFolder(folderId: Long, newName: String) {
        val normalized = newName.trim()
        if (normalized.isNotEmpty()) {
            folderDao.renameFolder(folderId, normalized)
        }
    }

    suspend fun deleteFolder(folderId: Long) {
        val folder = folderDao.getFolderById(folderId) ?: return
        if (folder.isSystem) return

        val foldersToDelete = collectFolderTree(folder)
        for (currentFolder in foldersToDelete.asReversed()) {
            val photos = photoDao.getPhotosByFolderOnce(currentFolder.id)
            for (photo in photos) {
                deletePhoto(photo.id)
            }
            folderDao.deleteFolder(currentFolder.id)
        }
    }

    private suspend fun collectFolderTree(folder: FolderEntity): List<FolderEntity> {
        val descendants = folderDao.getChildFoldersOnce(folder.id)
        return listOf(folder) + descendants.flatMap { collectFolderTree(it) }
    }

    suspend fun createTag(name: String, isLocation: Boolean = false): TagEntity? {
        val normalized = name.trim()
        if (normalized.isEmpty()) return null
        val normalizedName = normalized.lowercase()
        if (tagDao.existsWithNormalizedName(normalizedName, isLocation)) return null

        val tag = TagEntity(
            name = normalized,
            normalizedName = normalizedName,
            isLocation = isLocation
        )
        val id = tagDao.insertTag(tag)
        return tagDao.getTagById(id)
    }

    suspend fun createOrGetTag(name: String, isLocation: Boolean = false): TagEntity? {
        val normalized = name.trim()
        if (normalized.isEmpty()) return null

        val normalizedName = normalized.lowercase()
        return tagDao.getTagByNormalizedName(normalizedName, isLocation)
            ?: runCatching {
                val id = tagDao.insertTag(
                    TagEntity(
                        name = normalized,
                        normalizedName = normalizedName,
                        isLocation = isLocation
                    )
                )
                tagDao.getTagById(id)
            }.getOrNull()
    }

    suspend fun renameTag(tagId: Long, newName: String) {
        val normalized = newName.trim()
        val normalizedName = normalized.lowercase()
        val existingTag = tagDao.getTagById(tagId)
        if (normalized.isNotEmpty() && existingTag != null &&
            !tagDao.existsWithNormalizedName(normalizedName, existingTag.isLocation, tagId)
        ) {
            tagDao.renameTag(tagId, normalized, normalizedName)
        }
    }

    suspend fun deleteTag(tagId: Long) {
        tagDao.clearTagRelations(tagId)
        tagDao.deleteTag(tagId)
    }

    suspend fun savePhoto(
        sourcePath: String,
        folderId: Long,
        tagIds: List<Long>,
        createdAt: Long = System.currentTimeMillis(),
        latitude: Double? = null,
        longitude: Double? = null
    ): PhotoEntity? {
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.isFile) return null

        val validFolderId = if (folderId <= 0L) {
            ensureSystemFolder().id
        } else {
            folderId
        }

        val targetDir = File(context.filesDir, "photos").apply { mkdirs() }
        val targetFile = File(targetDir, "${UUID.randomUUID()}.jpg")
        val temporaryTarget = File(targetDir, ".${targetFile.name}.pending")

        val photo = PhotoEntity(
            id = UUID.randomUUID().toString(),
            fileName = targetFile.name,
            folderId = validFolderId,
            createdAt = createdAt,
            savedAt = System.currentTimeMillis(),
            sizeBytes = targetFile.length(),
            width = 0,
            height = 0,
            mimeType = "image/jpeg",
            latitude = latitude,
            longitude = longitude
        )

        try {
            sourceFile.copyTo(temporaryTarget, overwrite = false)
            if (!temporaryTarget.renameTo(targetFile)) {
                error("Could not finalize photo file")
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(targetFile.absolutePath, bounds)
            val finalizedPhoto = photo.copy(
                sizeBytes = targetFile.length(),
                width = bounds.outWidth.coerceAtLeast(0),
                height = bounds.outHeight.coerceAtLeast(0)
            )
            database.withTransaction {
                photoDao.insertPhoto(finalizedPhoto)
                if (tagIds.isNotEmpty()) {
                    photoDao.insertPhotoTags(tagIds.map { PhotoTagCrossRef(finalizedPhoto.id, it) })
                }
            }
            discardPendingPhoto(sourcePath)
            return finalizedPhoto
        } catch (exception: Exception) {
            temporaryTarget.delete()
            targetFile.delete()
            return null
        }
    }

    suspend fun getPhotoById(photoId: String): PhotoEntity? = photoDao.getPhotoById(photoId)

    suspend fun getTagsForPhoto(photoId: String): List<TagEntity> {
        val relations = photoDao.getPhotoTagRelations(photoId)
        if (relations.isEmpty()) return emptyList()
        return tagDao.getTagsByIds(relations.map { it.tagId })
    }

    suspend fun getPhotoIdsForTags(tagIds: List<Long>, matchAll: Boolean): List<String> {
        if (tagIds.isEmpty()) return emptyList()
        return if (matchAll) {
            photoDao.getPhotoIdsWithAllTags(tagIds, tagIds.size)
        } else {
            photoDao.getPhotoIdsWithAnyTag(tagIds)
        }
    }

    suspend fun setPhotoTags(photoId: String, tagIds: List<Long>) {
        photoDao.clearPhotoTags(photoId)
        if (tagIds.isEmpty()) return
        photoDao.insertPhotoTags(tagIds.map { PhotoTagCrossRef(photoId, it) })
    }

    suspend fun movePhoto(photoId: String, folderId: Long): Boolean {
        if (photoDao.getPhotoById(photoId) == null || folderDao.getFolderById(folderId) == null) {
            return false
        }
        photoDao.movePhotoToFolder(photoId, folderId)
        return true
    }

    suspend fun deletePhoto(photoId: String) {
        val photo = photoDao.getPhotoById(photoId) ?: return
        val photoFile = getPhotoFile(photo)
        val stagedFile = File(photoFile.parentFile, ".delete-${photo.id}-${UUID.randomUUID()}.tmp")

        if (photoFile.exists() && !photoFile.renameTo(stagedFile)) {
            throw IOException("Unable to stage photo file for deletion: ${photoFile.name}")
        }

        try {
            database.withTransaction {
                photoDao.clearPhotoTags(photoId)
                photoDao.deletePhotoById(photoId)
            }
        } catch (exception: Exception) {
            if (stagedFile.exists() && !stagedFile.renameTo(photoFile)) {
                throw IOException(
                    "Database deletion failed and the photo file could not be restored: ${photoFile.name}",
                    exception
                )
            }
            throw exception
        }

        if (stagedFile.exists() && !stagedFile.delete()) {
            throw IOException("Photo database record was deleted, but the file could not be removed: ${photoFile.name}")
        }
    }

    suspend fun getFolderById(folderId: Long): FolderEntity? = folderDao.getFolderById(folderId)

    fun getPhotoFile(photo: PhotoEntity): File = File(context.filesDir, "photos/${photo.fileName}")

    fun discardPendingPhoto(sourcePath: String) {
        val sourceFile = File(sourcePath)
        val cameraDir = File(context.cacheDir, "camera").absolutePath
        if (sourceFile.absolutePath.startsWith(cameraDir)) {
            sourceFile.delete()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PhotoRepository? = null

        fun getInstance(context: Context): PhotoRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = PhotoRepository(
                    context = context.applicationContext,
                    database = PhotoOrganizerDatabase.getDatabase(context.applicationContext)
                )
                INSTANCE = instance
                instance
            }
        }
    }
}
