package com.photoorganizer.ui.screens.home

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.photoorganizer.R
import com.photoorganizer.model.FolderEntity
import com.photoorganizer.model.PhotoEntity
import com.photoorganizer.ui.viewmodel.PhotoViewModel
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: PhotoViewModel = viewModel(),
    onOpenCamera: (Long?) -> Unit = {},
    onOpenTags: () -> Unit = {},
    onOpenPhoto: (String) -> Unit = {},
    onExportPhotos: (List<PhotoEntity>) -> Unit = {}
) {
    val context = LocalContext.current
    val folders by viewModel.folders.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val tags by viewModel.tags.collectAsState()
    var folderName by remember { mutableStateOf("") }
    var currentFolderId by remember { mutableStateOf<Long?>(null) }
    var folderToDelete by remember { mutableStateOf<FolderEntity?>(null) }
    var folderForMenu by remember { mutableStateOf<FolderEntity?>(null) }
    var folderToRename by remember { mutableStateOf<FolderEntity?>(null) }
    var renameFolderName by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var tagMatchAll by remember { mutableStateOf(false) }
    var matchingPhotoIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedPhotoIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(selectedTagIds, tagMatchAll) {
        matchingPhotoIds = viewModel
            .getPhotoIdsForTags(selectedTagIds.toList(), tagMatchAll)
            .toSet()
    }
    var isAddMenuExpanded by remember { mutableStateOf(false) }
    var isCreateFolderDialogVisible by remember { mutableStateOf(false) }

    val currentFolder = currentFolderId?.let { id -> folders.firstOrNull { it.id == id } }
    val folderById = remember(folders) { folders.associateBy { it.id } }
    val folderPath = buildList {
        var folder = currentFolder
        val visitedIds = mutableSetOf<Long>()
        while (folder != null && visitedIds.add(folder.id)) {
            add(folder)
            folder = folder.parentId?.let(folderById::get)
        }
    }.asReversed()
    val visibleFolders = folders.filter { it.parentId == currentFolderId }
    val photosInCurrentFolder = if (currentFolderId == null) {
        val rootFolderIds = visibleFolders.map { it.id }.toSet()
        photos.filter { it.folderId in rootFolderIds }
    } else {
        photos.filter { it.folderId == currentFolderId }
    }
    val visiblePhotos = if (selectedTagIds.isEmpty()) {
        photosInCurrentFolder
    } else {
        photosInCurrentFolder.filter { it.id in matchingPhotoIds }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedPhotoIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${selectedPhotoIds.size} selected")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    onExportPhotos(photos.filter { it.id in selectedPhotoIds })
                                    selectedPhotoIds = emptySet()
                                }
                            ) { Text("Share") }
                            TextButton(onClick = { selectedPhotoIds = emptySet() }) {
                                Text("Cancel")
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.tripin_logo),
                        contentDescription = "TriPin logo",
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "TriPin",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Text(
                    text = "Organize photos with folders, tags, and quick capture.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { onOpenCamera(currentFolderId) }, modifier = Modifier.weight(1f)) {
                        Text("Camera")
                    }
                    Button(onClick = onOpenTags, modifier = Modifier.weight(1f)) {
                        Text("Tags")
                    }
                }

                if (tags.isNotEmpty()) {
                    Text("Filter by tags", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tags.forEach { tag ->
                            FilterChip(
                                selected = tag.id in selectedTagIds,
                                onClick = {
                                    selectedTagIds = if (tag.id in selectedTagIds) {
                                        selectedTagIds - tag.id
                                    } else {
                                        selectedTagIds + tag.id
                                    }
                                },
                                label = { Text(tag.name) }
                            )
                        }
                        if (selectedTagIds.size > 1) {
                            TextButton(onClick = { tagMatchAll = !tagMatchAll }) {
                                Text(if (tagMatchAll) "Match: ALL" else "Match: ANY")
                            }
                        }
                    }
                }

            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (folderPath.isEmpty()) {
                            "Folders"
                        } else {
                            "Folders / " + folderPath.joinToString(" / ") { it.name }
                        }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentFolder != null && !currentFolder.isSystem) {
                            IconButton(onClick = { folderToDelete = currentFolder }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete folder"
                                )
                            }
                        }
                        if (currentFolder != null) {
                            TextButton(onClick = { currentFolderId = currentFolder.parentId }) {
                                Text("Back")
                            }
                        }
                    }
                }
            }
        }

        items(visibleFolders) { folder ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { currentFolderId = folder.id },
                        onLongClick = {
                            if (!folder.isSystem) folderForMenu = folder
                        }
                    ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📁",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (folderForMenu?.id == folder.id) {
                        DropdownMenu(
                            expanded = true,
                            onDismissRequest = { folderForMenu = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Rename") },
                                onClick = {
                                    renameFolderName = folder.name
                                    folderToRename = folder
                                    folderForMenu = null
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    folderToDelete = folder
                                    folderForMenu = null
                                }
                            )
                        }
                    }
                }
            }
        }

        if (visiblePhotos.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (photos.isEmpty()) {
                            "No photos yet. Take the first shot from the camera screen."
                        } else if (selectedTagIds.isNotEmpty()) {
                            "No photos match the selected tags in this folder."
                        } else {
                            "This folder has no photos yet."
                        },
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(visiblePhotos) { photo ->
            PhotoGridItem(
                photo = photo,
                context = context,
                selected = photo.id in selectedPhotoIds,
                onClick = {
                    if (selectedPhotoIds.isEmpty()) {
                        onOpenPhoto(photo.id)
                    } else {
                        selectedPhotoIds = if (photo.id in selectedPhotoIds) {
                            selectedPhotoIds - photo.id
                        } else {
                            selectedPhotoIds + photo.id
                        }
                    }
                },
                onLongClick = {
                    selectedPhotoIds = if (photo.id in selectedPhotoIds) {
                        selectedPhotoIds - photo.id
                    } else {
                        selectedPhotoIds + photo.id
                    }
                }
            )
        }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            DropdownMenu(
                expanded = isAddMenuExpanded,
                onDismissRequest = { isAddMenuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Create folder") },
                    onClick = {
                        isAddMenuExpanded = false
                        isCreateFolderDialogVisible = true
                    }
                )
                DropdownMenuItem(
                    text = { Text("Manage tags") },
                    onClick = {
                        isAddMenuExpanded = false
                        onOpenTags()
                    }
                )
            }

            FloatingActionButton(onClick = { isAddMenuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        }
    }

    if (isCreateFolderDialogVisible) {
        AlertDialog(
            onDismissRequest = {
                isCreateFolderDialogVisible = false
                folderName = ""
            },
            title = { Text("Create folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    singleLine = true,
                    label = { Text("Folder name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            viewModel.createFolder(folderName.trim(), currentFolderId)
                            folderName = ""
                            isCreateFolderDialogVisible = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isCreateFolderDialogVisible = false
                        folderName = ""
                    }
                ) { Text("Cancel") }
            }
        )
    }

    folderToRename?.let { folder ->
        AlertDialog(
            onDismissRequest = {
                folderToRename = null
                renameFolderName = ""
            },
            title = { Text("Rename folder") },
            text = {
                OutlinedTextField(
                    value = renameFolderName,
                    onValueChange = { renameFolderName = it },
                    singleLine = true,
                    label = { Text("Folder name") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameFolderName.isNotBlank()) {
                            viewModel.renameFolder(folder.id, renameFolderName.trim())
                            folderToRename = null
                            renameFolderName = ""
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        folderToRename = null
                        renameFolderName = ""
                    }
                ) { Text("Cancel") }
            }
        )
    }

    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text("Delete folder?") },
            text = { Text("The folder, nested folders, and contained photos will be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFolder(folder.id)
                        folderToDelete = null
                        if (currentFolderId == folder.id) currentFolderId = folder.parentId
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun PhotoGridItem(
    photo: PhotoEntity,
    context: android.content.Context,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val imageFile = File(context.filesDir, "photos/${photo.fileName}")
    val request = ImageRequest.Builder(context)
        .data(Uri.fromFile(imageFile))
        .crossfade(true)
        .build()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .then(
                if (selected) {
                    Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp)
        , colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Photo thumbnail",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
        )
    }
}
