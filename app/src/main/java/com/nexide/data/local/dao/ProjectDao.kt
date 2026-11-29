package com.nexide.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.nexide.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects")
    fun getAllProjects(): Flow<List<ProjectEntity>>
}