package com.photoorganizer.ui.screens.photo

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.photoorganizer.location.resolveCity
import com.photoorganizer.ui.viewmodel.PhotoOperation
import com.photoorganizer.ui.viewmodel.PhotoOperationState
import com.photoorganizer.ui.viewmodel.PhotoViewModel
import com.photoorganizer.ui.share.sharePhotos
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailScreen(
    photoId: String,
    viewModel: PhotoViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val photo by viewModel.getPhotoById(photoId).collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    val deleteError = operationState as? PhotoOperationState.Error
    var tags by remember(photoId) { mutableStateOf(emptyList<com.photoorganizer.model.TagEntity>()) }
    var city by remember(photoId) { mutableStateOf<String?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showActionsMenu by remember { mutableStateOf(false) }
    var showEditTagsDialog by remember { mutableStateOf(false) }
    var editedTagIds by remember { mutableStateOf(emptySet<Long>()) }

    LaunchedEffect(photoId) {
        viewModel.clearOperationState()
        tags = viewModel.getTagsForPhotoSuspend(photoId)
        editedTagIds = tags.map { it.id }.toSet()
    }

    LaunchedEffect(operationState) {
        val success = operationState as? PhotoOperationState.Success
        if (success?.operation == PhotoOperation.Delete
        ) {
            viewModel.clearOperationState()
            onBack()
        }
    }

    val currentPhoto = photo
    if (currentPhoto == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Photo not found", modifier = Modifier.padding(16.dp))
        }
        return
    }

    LaunchedEffect(currentPhoto.id, currentPhoto.latitude, currentPhoto.longitude) {
        city = if (currentPhoto.latitude != null && currentPhoto.longitude != null) {
            resolveCity(context, currentPhoto.latitude, currentPhoto.longitude)
        } else {
            null
        }
    }

    val imageFile = File(context.filesDir, "photos/${currentPhoto.fileName}")
    val sizeInMegabytes = currentPhoto.sizeBytes / (1024.0 * 1024.0)
    val locationText = if (currentPhoto.latitude != null && currentPhoto.longitude != null) {
        String.format(
            Locale.US,
            "%.6f, %.6f",
            currentPhoto.latitude,
            currentPhoto.longitude
        )
    } else {
        "Location not available"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showActionsMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Photo actions"
                            )
                        }
                        DropdownMenu(
                            expanded = showActionsMenu,
                            onDismissRequest = { showActionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export") },
                                onClick = {
                                    showActionsMenu = false
                                    sharePhotos(context, listOf(currentPhoto))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    showActionsMenu = false
                                    showDeleteConfirmation = true
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.fromFile(imageFile))
                    .crossfade(true)
                    .build(),
                contentDescription = "Photo detail",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )

            Text("File: ${currentPhoto.fileName}")
            Text("Created: ${currentPhoto.createdAt}")
            Text(String.format(Locale.US, "Size: %.2f MB", sizeInMegabytes))
            Text("Location: $locationText")
            city?.let { Text("City: $it") }
            Text("Location tags: ${tags.filter { it.isLocation }.joinToString { it.name.ifBlank { "Unnamed" } }}")
            Text("Other tags: ${tags.filter { !it.isLocation }.joinToString { it.name.ifBlank { "Unnamed" } }}")
            Button(onClick = {
                editedTagIds = tags.map { it.id }.toSet()
                showEditTagsDialog = true
            }) {
                Text("Edit tags")
            }
            if (deleteError?.operation == PhotoOperation.Delete) {
                Text(
                    text = deleteError.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete photo?") },
            text = { Text("The photo and its local metadata will be deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePhoto(photoId)
                        showDeleteConfirmation = false
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditTagsDialog) {
        AlertDialog(
            onDismissRequest = { showEditTagsDialog = false },
            title = { Text("Edit tags") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Location tags", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        viewModel.tags.collectAsState().value.filter { it.isLocation }.forEach { tag ->
                            FilterChip(
                                selected = tag.id in editedTagIds,
                                onClick = {
                                    editedTagIds = if (tag.id in editedTagIds) {
                                        editedTagIds - tag.id
                                    } else {
                                        editedTagIds + tag.id
                                    }
                                },
                                label = { Text(tag.name) }
                            )
                        }
                    }
                    Text("Other tags", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        viewModel.tags.collectAsState().value.filter { !it.isLocation }.forEach { tag ->
                            FilterChip(
                                selected = tag.id in editedTagIds,
                                onClick = {
                                    editedTagIds = if (tag.id in editedTagIds) {
                                        editedTagIds - tag.id
                                    } else {
                                        editedTagIds + tag.id
                                    }
                                },
                                label = { Text(tag.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setPhotoTags(photoId, editedTagIds.toList())
                    tags = viewModel.tags.value.filter { it.id in editedTagIds }
                    showEditTagsDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                Button(onClick = { showEditTagsDialog = false }) { Text("Cancel") }
            }
        )
    }
}
