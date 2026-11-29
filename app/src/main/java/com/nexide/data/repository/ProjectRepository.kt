package com.nexide.data.repository

import com.nexide.data.local.dao.ProjectDao
import javax.inject.Inject

class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    fun getProjects() = projectDao.getAllProjects()
}