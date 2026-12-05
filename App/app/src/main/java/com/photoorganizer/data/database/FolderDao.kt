package com.photoorganizer.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.photoorganizer.model.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY name ASC")
    fun getAllFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE parentId IS NULL ORDER BY name ASC")
    fun getRootFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE parentId = :parentId ORDER BY name ASC")
    fun getChildFolders(parentId: Long?): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE parentId = :parentId ORDER BY name ASC")
    suspend fun getChildFoldersOnce(parentId: Long): List<FolderEntity>

    @Query("""
        WITH RECURSIVE folder_tree AS (
            SELECT * FROM folders WHERE id = :folderId
            UNION ALL
            SELECT folders.* FROM folders
            INNER JOIN folder_tree ON folders.parentId = folder_tree.id
        )
        SELECT * FROM folder_tree
    """)
    suspend fun getFolderTree(folderId: Long): List<FolderEntity>

    @Query("SELECT * FROM folders WHERE id = :folderId")
    suspend fun getFolderById(folderId: Long): FolderEntity?

    @Query("SELECT * FROM folders WHERE isSystem = 1 ORDER BY name ASC")
    suspend fun getSystemFolders(): List<FolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: FolderEntity): Long

    @Query("UPDATE folders SET name = :newName WHERE id = :folderId")
    suspend fun renameFolder(folderId: Long, newName: String)

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: Long)

    @Query("DELETE FROM folders WHERE id IN (:folderIds)")
    suspend fun deleteFolders(folderIds: List<Long>)
}
