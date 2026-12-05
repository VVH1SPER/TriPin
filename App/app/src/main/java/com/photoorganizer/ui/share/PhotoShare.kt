package com.photoorganizer.ui.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.photoorganizer.model.PhotoEntity
import java.io.File

fun sharePhotos(context: Context, photos: List<PhotoEntity>) {
    val files = photos.map { photo ->
        photo to File(context.filesDir, "photos/${photo.fileName}")
    }.filter { (_, file) -> file.isFile }

    if (files.isEmpty()) {
        Toast.makeText(context, "Photo files are not available", Toast.LENGTH_SHORT).show()
        return
    }

    val uris = files.map { (photo, file) ->
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        ) to photo.mimeType
    }
    val shareIntent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).apply {
            type = uris.first().second
            putExtra(Intent.EXTRA_STREAM, uris.first().first)
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putParcelableArrayListExtra(
                Intent.EXTRA_STREAM,
                ArrayList(uris.map { it.first })
            )
        }
    }.apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(Intent.createChooser(shareIntent, "Share photos"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app can share these photos", Toast.LENGTH_SHORT).show()
    }
}
