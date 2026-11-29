package com.nexide.data.repository

import com.nexide.data.local.dao.BuildDao
import javax.inject.Inject

class BuildRepository @Inject constructor(
    private val buildDao: BuildDao
) {
    suspend fun getBuilds(projectId: String) = buildDao.getBuildsForProject(projectId)
}