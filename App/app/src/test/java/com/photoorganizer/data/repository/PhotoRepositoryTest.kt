package com.photoorganizer.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.photoorganizer.data.database.PhotoOrganizerDatabase
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class PhotoRepositoryTest {
    private lateinit var context: Context
    private lateinit var database: PhotoOrganizerDatabase
    private lateinit var repository: PhotoRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            PhotoOrganizerDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = PhotoRepository(context, database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveAndDeletePhotoKeepsDatabaseAndFilesInSync() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val sourceFile = File(context.cacheDir, "source-photo.jpg").apply {
            writeText("test photo")
        }

        val photo = repository.savePhoto(
            sourcePath = sourceFile.path,
            folderId = folder.id,
            tagIds = emptyList(),
            latitude = 48.1486,
            longitude = 17.1077
        )

        assertNotNull(photo)
        val savedPhoto = requireNotNull(photo)
        val savedFile = repository.getPhotoFile(savedPhoto)
        assertTrue(savedFile.exists())
        assertNotNull(database.photoDao().getPhotoById(savedPhoto.id))
        assertEquals(48.1486, requireNotNull(savedPhoto.latitude), 0.0001)
        assertEquals(17.1077, requireNotNull(savedPhoto.longitude), 0.0001)

        repository.deletePhoto(savedPhoto.id)

        assertNull(database.photoDao().getPhotoById(savedPhoto.id))
        assertFalse(savedFile.exists())
    }

    @Test
    fun savePhotoWithUnknownTagDoesNotLeaveDatabaseRecordOrFile() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val sourceFile = File(context.cacheDir, "invalid-tag-photo.jpg").apply {
            writeText("test photo")
        }

        try {
            repository.savePhoto(sourceFile.path, folder.id, listOf(999L))
            error("Saving with an unknown tag should fail")
        } catch (_: Exception) {
            // Expected: the Room transaction rolls back the photo insert.
        }

        assertTrue(database.photoDao().getAllPhotos().first().isEmpty())
        assertTrue(File(context.filesDir, "photos").listFiles().orEmpty().isEmpty())
    }

    @Test
    fun savePhotoWithMissingSourceDoesNotChangeDatabaseOrStorage() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val photosDirectory = File(context.filesDir, "photos")
        val filesBefore = photosDirectory.listFiles().orEmpty().map { it.name }.toSet()

        val photo = repository.savePhoto(
            sourcePath = File(context.cacheDir, "missing-photo.jpg").path,
            folderId = folder.id,
            tagIds = emptyList()
        )

        assertNull(photo)
        assertTrue(database.photoDao().getAllPhotos().first().isEmpty())
        assertEquals(filesBefore, photosDirectory.listFiles().orEmpty().map { it.name }.toSet())
    }

    @Test
    fun savePhotoWithDirectorySourceDoesNotLeavePartialFile() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val sourceDirectory = File(context.cacheDir, "photo-directory").apply {
            mkdirs()
            File(this, "nested.txt").writeText("not a photo")
        }
        val photosDirectory = File(context.filesDir, "photos")
        val filesBefore = photosDirectory.listFiles().orEmpty().map { it.name }.toSet()

        val photo = repository.savePhoto(sourceDirectory.path, folder.id, emptyList())

        assertNull(photo)
        assertTrue(database.photoDao().getAllPhotos().first().isEmpty())
        assertEquals(filesBefore, photosDirectory.listFiles().orEmpty().map { it.name }.toSet())
    }

    @Test
    fun deletePhotoRemovesDatabaseRecordWhenLocalFileIsAlreadyMissing() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val sourceFile = File(context.cacheDir, "missing-before-delete.jpg").apply {
            writeText("test photo")
        }
        val photo = requireNotNull(repository.savePhoto(sourceFile.path, folder.id, emptyList()))
        val savedFile = repository.getPhotoFile(photo)
        assertTrue(savedFile.delete())

        repository.deletePhoto(photo.id)

        assertNull(database.photoDao().getPhotoById(photo.id))
    }

    @Test
    fun systemFolderCannotBeDeleted() = runBlocking {
        val systemFolder = repository.ensureSystemFolder()

        repository.deleteFolder(systemFolder.id)

        assertNotNull(database.folderDao().getFolderById(systemFolder.id))
    }

    @Test
    fun blankFolderNameDoesNotCreateFolder() = runBlocking {
        val blankFolder = repository.createFolder("   ")

        assertNull(blankFolder)
        assertTrue(database.folderDao().getAllFolders().first().isEmpty())
    }

    @Test
    fun deletingFolderRemovesDescendantPhotosAndFiles() = runBlocking {
        val parent = repository.createFolder("Trips") ?: error("Parent folder was not created")
        val child = repository.createFolder("Slovakia", parent.id)
            ?: error("Child folder was not created")
        val sourceFile = File(context.cacheDir, "nested-photo.jpg").apply {
            writeText("nested test photo")
        }
        val photo = requireNotNull(repository.savePhoto(sourceFile.path, child.id, emptyList()))
        val savedFile = repository.getPhotoFile(photo)

        repository.deleteFolder(parent.id)

        assertNull(database.folderDao().getFolderById(parent.id))
        assertNull(database.folderDao().getFolderById(child.id))
        assertNull(database.photoDao().getPhotoById(photo.id))
        assertFalse(savedFile.exists())
    }

    @Test
    fun movingPhotoToAnotherFolderPreservesTagsAndMetadata() = runBlocking {
        val sourceFolder = repository.createFolder("Source") ?: error("Source folder was not created")
        val targetFolder = repository.createFolder("Target") ?: error("Target folder was not created")
        val tag = requireNotNull(repository.createTag("Travel"))
        val sourceFile = File(context.cacheDir, "movable-photo.jpg").apply {
            writeText("movable test photo")
        }
        val photo = requireNotNull(
            repository.savePhoto(
                sourcePath = sourceFile.path,
                folderId = sourceFolder.id,
                tagIds = listOf(tag.id),
                latitude = 48.1486,
                longitude = 17.1077
            )
        )

        repository.movePhoto(photo.id, targetFolder.id)

        val movedPhoto = requireNotNull(repository.getPhotoById(photo.id))
        assertEquals(targetFolder.id, movedPhoto.folderId)
        assertEquals(photo.id, movedPhoto.id)
        assertEquals(photo.fileName, movedPhoto.fileName)
        assertEquals(photo.latitude, movedPhoto.latitude)
        assertEquals(photo.longitude, movedPhoto.longitude)
        assertEquals(listOf(tag.id), repository.getTagsForPhoto(photo.id).map { it.id })
    }

    @Test
    fun movingPhotoToUnknownFolderLeavesPhotoUnchanged() = runBlocking {
        val sourceFolder = repository.createFolder("Source") ?: error("Source folder was not created")
        val sourceFile = File(context.cacheDir, "invalid-target-photo.jpg").apply {
            writeText("photo with invalid target")
        }
        val photo = requireNotNull(repository.savePhoto(sourceFile.path, sourceFolder.id, emptyList()))

        val moved = repository.movePhoto(photo.id, 999_999L)

        assertFalse(moved)
        assertEquals(sourceFolder.id, requireNotNull(repository.getPhotoById(photo.id)).folderId)
    }

    @Test
    fun tagsRejectDuplicatesAndSupportAnyAndAllFiltering() = runBlocking {
        val folder = repository.ensureSystemFolder()
        val travel = requireNotNull(repository.createTag("Travel"))
        val beach = requireNotNull(repository.createTag("Beach"))

        assertNull(repository.createTag(" travel "))

        val firstSource = File(context.cacheDir, "first-photo.jpg").apply { writeText("first") }
        val secondSource = File(context.cacheDir, "second-photo.jpg").apply { writeText("second") }
        val firstPhoto = requireNotNull(
            repository.savePhoto(firstSource.path, folder.id, listOf(travel.id, beach.id))
        )
        val secondPhoto = requireNotNull(
            repository.savePhoto(secondSource.path, folder.id, listOf(travel.id))
        )

        val anyMatches = repository.getPhotoIdsForTags(listOf(travel.id, beach.id), matchAll = false)
        val allMatches = repository.getPhotoIdsForTags(listOf(travel.id, beach.id), matchAll = true)

        assertEquals(setOf(firstPhoto.id, secondPhoto.id), anyMatches.toSet())
        assertEquals(setOf(firstPhoto.id), allMatches.toSet())

        repository.renameTag(travel.id, "Trips")
        assertEquals("Trips", repository.getTagsForPhoto(secondPhoto.id).single().name)

        repository.deleteTag(beach.id)
        assertEquals(listOf("Trips"), repository.getTagsForPhoto(firstPhoto.id).map { it.name })
    }

    @Test
    fun createOrGetTagReusesExistingTag() = runBlocking {
        val first = requireNotNull(repository.createOrGetTag("Bratislava Castle"))
        val second = requireNotNull(repository.createOrGetTag(" bratislava castle "))

        assertEquals(first.id, second.id)
        assertEquals(1, database.tagDao().getTagsByIds(listOf(first.id)).size)
    }
}
