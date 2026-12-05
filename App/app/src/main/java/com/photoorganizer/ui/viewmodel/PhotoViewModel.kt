package com.photoorganizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.photoorganizer.data.repository.PhotoRepository
import com.photoorganizer.model.FolderEntity
import com.photoorganizer.model.PhotoEntity
import com.photoorganizer.model.TagEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow

enum class PhotoOperation {
    Save,
    Delete
}

sealed interface PhotoOperationState {
    data object Idle : PhotoOperationState
    data class Loading(val operation: PhotoOperation) : PhotoOperationState
    data class Success(val operation: PhotoOperation, val message: String) : PhotoOperationState
    data class Error(val operation: PhotoOperation, val message: String) : PhotoOperationState
}

class PhotoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository.getInstance(application)

    val folders: StateFlow<List<FolderEntity>> = repository.observeFolders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val photos: StateFlow<List<PhotoEntity>> = repository.observePhotos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val tags: StateFlow<List<TagEntity>> = repository.observeTags()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _operationState = MutableStateFlow<PhotoOperationState>(PhotoOperationState.Idle)
    val operationState: StateFlow<PhotoOperationState> = _operationState

    init {
        viewModelScope.launch {
            repository.ensureSystemFolder()
        }
    }

    fun createFolder(name: String, parentId: Long? = null) {
        viewModelScope.launch {
            repository.createFolder(name, parentId)
        }
    }

    fun renameFolder(folderId: Long, newName: String) {
        viewModelScope.launch {
            repository.renameFolder(folderId, newName)
        }
    }

    fun deleteFolder(folderId: Long) {
        viewModelScope.launch {
            repository.deleteFolder(folderId)
        }
    }

    fun createTag(name: String, isLocation: Boolean = false) {
        viewModelScope.launch {
            repository.createTag(name, isLocation)
        }
    }

    suspend fun createOrGetTag(name: String, isLocation: Boolean = false): TagEntity? {
        return repository.createOrGetTag(name, isLocation)
    }

    fun renameTag(tagId: Long, newName: String) {
        viewModelScope.launch {
            repository.renameTag(tagId, newName)
        }
    }

    fun deleteTag(tagId: Long) {
        viewModelScope.launch {
            repository.deleteTag(tagId)
        }
    }

    fun savePhoto(
        sourcePath: String,
        folderId: Long,
        tagIds: List<Long>,
        createdAt: Long = System.currentTimeMillis(),
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        viewModelScope.launch {
            _operationState.value = PhotoOperationState.Loading(PhotoOperation.Save)
            try {
                val savedPhoto = repository.savePhoto(
                    sourcePath = sourcePath,
                    folderId = folderId,
                    tagIds = tagIds,
                    createdAt = createdAt,
                    latitude = latitude,
                    longitude = longitude
                )
                _operationState.value = if (savedPhoto == null) {
                    PhotoOperationState.Error(PhotoOperation.Save, "Photo could not be saved.")
                } else {
                    PhotoOperationState.Success(PhotoOperation.Save, "Photo saved.")
                }
            } catch (exception: Exception) {
                _operationState.value = PhotoOperationState.Error(
                    PhotoOperation.Save,
                    exception.message ?: "Photo could not be saved."
                )
            }
        }
    }

    fun discardPendingPhoto(sourcePath: String) {
        repository.discardPendingPhoto(sourcePath)
    }

    fun getPhotoById(photoId: String): StateFlow<PhotoEntity?> {
        return photos
            .map { list -> list.firstOrNull { it.id == photoId } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )
    }

    fun deletePhoto(photoId: String) {
        viewModelScope.launch {
            _operationState.value = PhotoOperationState.Loading(PhotoOperation.Delete)
            try {
                repository.deletePhoto(photoId)
                _operationState.value = PhotoOperationState.Success(PhotoOperation.Delete, "Photo deleted.")
            } catch (exception: Exception) {
                _operationState.value = PhotoOperationState.Error(
                    PhotoOperation.Delete,
                    exception.message ?: "Photo could not be deleted."
                )
            }
        }
    }

    fun clearOperationState() {
        _operationState.value = PhotoOperationState.Idle
    }

    fun movePhoto(photoId: String, folderId: Long) {
        viewModelScope.launch {
            repository.movePhoto(photoId, folderId)
        }
    }

    fun setPhotoTags(photoId: String, tagIds: List<Long>) {
        viewModelScope.launch {
            repository.setPhotoTags(photoId, tagIds)
        }
    }

    suspend fun getTagsForPhotoSuspend(photoId: String): List<TagEntity> {
        return repository.getTagsForPhoto(photoId)
    }

    suspend fun getPhotoIdsForTags(tagIds: List<Long>, matchAll: Boolean): List<String> {
        return repository.getPhotoIdsForTags(tagIds, matchAll)
    }
}
