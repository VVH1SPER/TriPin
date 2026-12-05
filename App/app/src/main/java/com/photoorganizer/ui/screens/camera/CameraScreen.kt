package com.photoorganizer.ui.screens.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.photoorganizer.location.PlaceSuggestion
import com.photoorganizer.location.resolveCity
import com.photoorganizer.location.resolvePlaceSuggestion
import com.photoorganizer.location.PlaceSearchResult
import com.photoorganizer.location.searchPlaces
import com.photoorganizer.ui.viewmodel.PhotoOperation
import com.photoorganizer.ui.viewmodel.PhotoOperationState
import com.photoorganizer.ui.viewmodel.PhotoViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executor
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    viewModel: PhotoViewModel = viewModel(),
    onBack: () -> Unit,
    initialFolderId: Long? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val folders by viewModel.folders.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    val saveError = operationState as? PhotoOperationState.Error

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasLocationPermission by remember {
        mutableStateOf(hasLocationPermission(context))
    }
    var photoLocation by remember { mutableStateOf<Location?>(null) }
    var photoCity by remember { mutableStateOf<String?>(null) }
    var photoPlaceSuggestion by remember { mutableStateOf<PlaceSuggestion?>(null) }
    var placeQuery by remember { mutableStateOf("") }
    var placeSearchResults by remember { mutableStateOf(emptyList<PlaceSearchResult>()) }
    val coroutineScope = rememberCoroutineScope()

    fun updatePhotoLocation(location: Location?) {
        photoLocation = location
        photoCity = null
        photoPlaceSuggestion = null
        if (location != null) {
            coroutineScope.launch {
                val city = resolveCity(context, location.latitude, location.longitude)
                photoCity = city
                photoPlaceSuggestion = resolvePlaceSuggestion(
                    context,
                    location.latitude,
                    location.longitude
                )
            }
        }
    }
    var capturedPhotoPath by remember { mutableStateOf<String?>(null) }
    var selectedFolderId by remember {
        mutableStateOf(initialFolderId ?: folders.firstOrNull { it.isSystem }?.id ?: 0L)
    }
    var selectedTagIds by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(folders) {
        if (selectedFolderId == 0L && folders.isNotEmpty()) {
            selectedFolderId = folders.firstOrNull { it.isSystem }?.id ?: folders.first().id
        }
    }

    LaunchedEffect(placeQuery, photoLocation) {
        if (placeQuery.trim().length < 3) {
            placeSearchResults = emptyList()
        } else {
            delay(400)
            placeSearchResults = searchPlaces(
                query = placeQuery,
                latitude = photoLocation?.latitude,
                longitude = photoLocation?.longitude
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions.values.any { it }
        if (hasLocationPermission) {
            requestCurrentLocation(context, ::updatePhotoLocation)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.clearOperationState()
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            requestCurrentLocation(context, ::updatePhotoLocation)
        }
    }

    LaunchedEffect(operationState) {
        val success = operationState as? PhotoOperationState.Success
        if (success?.operation == PhotoOperation.Save
        ) {
            viewModel.clearOperationState()
            capturedPhotoPath = null
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Camera") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        if (!hasCameraPermission) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Camera permission is required to use this feature")
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }
            return@Scaffold
        }

        if (capturedPhotoPath == null) {
            CameraContent(
                modifier = Modifier.padding(innerPadding),
                context = context,
                lifecycleOwner = lifecycleOwner,
                onCapture = { path ->
                    capturedPhotoPath = path
                    if (hasLocationPermission) {
                        requestCurrentLocation(context, ::updatePhotoLocation)
                    }
                }
            )
            return@Scaffold
        }

        val imageFile = File(capturedPhotoPath ?: return@Scaffold)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Review photo",
                style = MaterialTheme.typography.headlineSmall
            )
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.fromFile(imageFile))
                    .crossfade(true)
                    .build(),
                contentDescription = "Captured photo preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black, RoundedCornerShape(18.dp)),
            )

            Text("Choose folder")
            if (saveError?.operation == PhotoOperation.Save) {
                Text(
                    text = saveError.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = photoLocation?.let { location ->
                    String.format(
                        Locale.US,
                        "Location: %.6f, %.6f",
                        location.latitude,
                        location.longitude
                    )
                } ?: "Location: not available",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            photoCity?.let { city ->
                Text(
                    text = "City: $city",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (photoLocation != null) {
                Text("Location tags", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = placeQuery,
                    onValueChange = { placeQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search place on map") },
                    singleLine = true
                )
                placeSearchResults.forEach { result ->
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                val tag = viewModel.createOrGetTag(result.name, isLocation = true)
                                if (tag != null) selectedTagIds = selectedTagIds + tag.id
                                placeQuery = ""
                                placeSearchResults = emptyList()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(result.name)
                            Text(
                                result.displayName,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                PlaceTagRecommendation(
                    suggestion = photoPlaceSuggestion,
                    onAddTag = { tagName ->
                        coroutineScope.launch {
                            val tag = viewModel.createOrGetTag(tagName, isLocation = true)
                            if (tag != null) {
                                selectedTagIds = selectedTagIds + tag.id
                            }
                            photoPlaceSuggestion = null
                        }
                    },
                    onDismissSuggestion = { photoPlaceSuggestion = null }
                )
            }
            if (photoLocation == null && hasLocationPermission) {
                TextButton(
                    onClick = {
                        requestCurrentLocation(context, ::updatePhotoLocation)
                    }
                ) {
                    Text("Retry location")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                folders.forEach { folder ->
                    FilterChip(
                        selected = selectedFolderId == folder.id,
                        onClick = { selectedFolderId = folder.id },
                        label = { Text(folder.name) }
                    )
                }
            }

            Text("Other tags", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.filter { !it.isLocation }.forEach { tag ->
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
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        capturedPhotoPath?.let(viewModel::discardPendingPhoto)
                        viewModel.clearOperationState()
                        capturedPhotoPath = null
                    },
                    modifier = Modifier.weight(1f),
                    enabled = operationState !is PhotoOperationState.Loading
                ) {
                    Text("Retake")
                }
                Button(
                    onClick = {
                        viewModel.savePhoto(
                            sourcePath = capturedPhotoPath ?: return@Button,
                            folderId = selectedFolderId,
                            tagIds = selectedTagIds.toList(),
                            createdAt = System.currentTimeMillis(),
                            latitude = photoLocation?.latitude,
                            longitude = photoLocation?.longitude
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = operationState !is PhotoOperationState.Loading
                ) {
                    Text(if (operationState is PhotoOperationState.Loading) "Saving…" else "Save")
                }
            }
        }
    }

}

@Composable
fun PlaceTagRecommendation(
    suggestion: PlaceSuggestion?,
    onAddTag: (String) -> Unit,
    onDismissSuggestion: () -> Unit
) {
    var showManualTagDialog by remember { mutableStateOf(false) }
    var manualTagName by remember { mutableStateOf("") }

    if (suggestion == null) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("No nearby landmark found", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "You can add a place tag manually.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = { showManualTagDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add place tag")
                }
            }
        }
    } else {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Possible place", style = MaterialTheme.typography.labelLarge)
                Text(suggestion.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Recommendation from device geocoder. Confirm before adding.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onAddTag(suggestion.name) }) { Text("Add tag") }
                    TextButton(onClick = onDismissSuggestion) { Text("Not this place") }
                }
            }
        }
    }

    if (showManualTagDialog) {
        AlertDialog(
            onDismissRequest = { showManualTagDialog = false },
            title = { Text("Add place tag") },
            text = {
                OutlinedTextField(
                    value = manualTagName,
                    onValueChange = { manualTagName = it },
                    label = { Text("Place name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = manualTagName.trim().isNotEmpty(),
                    onClick = {
                        onAddTag(manualTagName)
                        manualTagName = ""
                        showManualTagDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showManualTagDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

private fun requestCurrentLocation(context: Context, onLocation: (Location?) -> Unit) {
    if (!hasLocationPermission(context)) {
        onLocation(null)
        return
    }

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val provider = when {
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> null
    }

    if (provider == null) {
        onLocation(null)
        return
    }

    val lastKnownLocation = try {
        locationManager.getLastKnownLocation(provider)
    } catch (_: SecurityException) {
        null
    }

    if (lastKnownLocation != null) {
        onLocation(lastKnownLocation)
    }

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            locationManager.getCurrentLocation(
                provider,
                CancellationSignal(),
                ContextCompat.getMainExecutor(context)
            ) { location -> onLocation(location ?: lastKnownLocation) }
        } else {
            onLocation(lastKnownLocation)
        }
    } catch (_: SecurityException) {
        onLocation(null)
    }
}

@Composable
private fun CameraContent(
    modifier: Modifier = Modifier,
    context: Context,
    lifecycleOwner: LifecycleOwner,
    onCapture: (String) -> Unit
) {
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(lensFacing) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Switch Camera",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            IconButton(
                onClick = {
                    takePhoto(
                        context = context,
                        imageCapture = imageCapture,
                        executor = ContextCompat.getMainExecutor(context),
                        onCapture = onCapture
                    )
                },
                modifier = Modifier
                    .size(72.dp)
                    .background(Color.White, CircleShape)
                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
            ) { }
        }
    }
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    executor: Executor,
    onCapture: (String) -> Unit
) {
    val photoDir = File(context.cacheDir, "camera")
    photoDir.mkdirs()

    val photoFile = File(
        photoDir,
        "JPEG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())}.jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                Toast.makeText(
                    context,
                    "Photo ready for review",
                    Toast.LENGTH_SHORT
                ).show()
                onCapture(photoFile.absolutePath)
            }

            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(
                    context,
                    "Error saving photo: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    )
}
