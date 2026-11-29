package com.nexide.data.repository

import com.nexide.data.local.dao.FileDao
import javax.inject.Inject

class FileRepository @Inject constructor(
    private val fileDao: FileDao
) {
    suspend fun getFiles(projectId: String) = fileDao.getFilesForProject(projectId)
}