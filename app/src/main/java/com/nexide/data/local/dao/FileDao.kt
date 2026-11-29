package com.nexide.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.nexide.data.local.entity.FileEntity

@Dao
interface FileDao {
    @Query("SELECT * FROM files WHERE projectId = :projectId")
    suspend fun getFilesForProject(projectId: String): List<FileEntity>
}