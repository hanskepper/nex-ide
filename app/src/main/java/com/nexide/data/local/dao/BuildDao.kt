package com.nexide.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.nexide.data.local.entity.BuildEntity

@Dao
interface BuildDao {
    @Query("SELECT * FROM builds WHERE projectId = :projectId")
    suspend fun getBuildsForProject(projectId: String): List<BuildEntity>
}