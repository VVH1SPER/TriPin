package com.photoorganizer.ui.screens.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.photoorganizer.ui.viewmodel.PhotoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsScreen(
    viewModel: PhotoViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val tags by viewModel.tags.collectAsState()
    var newTagName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var tagToRename by remember { mutableStateOf<com.photoorganizer.model.TagEntity?>(null) }
    var tagToDelete by remember { mutableStateOf<com.photoorganizer.model.TagEntity?>(null) }
    var renameName by remember { mutableStateOf("") }
    var tagError by remember { mutableStateOf<String?>(null) }
    val visibleTags = tags.filter { tag ->
        tag.name.contains(searchQuery.trim(), ignoreCase = true)
    }
    val visibleLocationTags = visibleTags.filter { it.isLocation }
    val visibleOtherTags = visibleTags.filter { !it.isLocation }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tags") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
            OutlinedTextField(
                value = newTagName,
                onValueChange = {
                    newTagName = it
                    tagError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("New tag") }
            )

            Button(
                onClick = {
                    if (newTagName.isNotBlank()) {
                        val normalizedName = newTagName.trim().lowercase()
                        if (tags.any { it.normalizedName == normalizedName }) {
                            tagError = "A tag with this name already exists."
                        } else {
                            viewModel.createTag(newTagName.trim())
                            newTagName = ""
                            tagError = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create tag")
            }

            tagError?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search tags") },
                singleLine = true
            )

            listOf(
                "Location tags" to visibleLocationTags,
                "Other tags" to visibleOtherTags
            ).forEach { (title, group) ->
                if (group.isNotEmpty()) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    group.forEach { tag ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(tag.name)
                                Row {
                                    IconButton(onClick = {
                                        renameName = tag.name
                                        tagError = null
                                        tagToRename = tag
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename tag")
                                    }
                                    IconButton(onClick = { tagToDelete = tag }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete tag")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    tagToRename?.let { tag ->
        AlertDialog(
            onDismissRequest = {
                tagToRename = null
                renameName = ""
            },
            title = { Text("Rename tag") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = renameName,
                        onValueChange = {
                            renameName = it
                            tagError = null
                        },
                        label = { Text("Tag name") },
                        singleLine = true
                    )
                    tagError?.let { error ->
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameName.isNotBlank()) {
                        val normalizedName = renameName.trim().lowercase()
                        if (tags.any { it.id != tag.id && it.normalizedName == normalizedName }) {
                            tagError = "A tag with this name already exists."
                        } else {
                            viewModel.renameTag(tag.id, renameName.trim())
                            tagToRename = null
                            renameName = ""
                            tagError = null
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    tagToRename = null
                    renameName = ""
                }) { Text("Cancel") }
            }
        )
    }

    tagToDelete?.let { tag ->
        AlertDialog(
            onDismissRequest = { tagToDelete = null },
            title = { Text("Delete tag?") },
            text = { Text("The tag will be removed from all photos.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTag(tag.id)
                    tagToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { tagToDelete = null }) { Text("Cancel") }
            }
        )
    }
}
