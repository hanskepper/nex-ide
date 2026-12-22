package com.nexide.data.repository

import com.nexide.data.local.ProjectDao
import com.nexide.data.local.FileDao
import com.nexide.data.local.BuildDao
import com.nexide.data.mapper.toDomain
import com.nexide.data.mapper.toEntity
import com.nexide.data.model.Build
import com.nexide.data.model.NexFile
import com.nexide.data.model.Project
import com.nexide.data.remote.BuildDto
import com.nexide.data.remote.FileDto
import com.nexide.data.remote.ProjectDto
import com.nexide.data.remote.SupabaseApis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao,
    private val api: SupabaseApis
) {

    fun observeAll(): Flow<List<Project>> =
        projectDao.observeAll().map { it.map { e -> e.toDomain() } }

    suspend fun refresh(ownerId: String): List<Project> {
        val remote = api.listProjects(ownerId)
        projectDao.upsertAll(remote.map { it.toDomain().toEntity() })
        return remote.map { it.toDomain() }
    }

    suspend fun create(project: Project): Project {
        val created = api.createProject(project.toDto())
        val domain = created.toDomain()
        projectDao.upsert(domain.toEntity())
        return domain
    }

    suspend fun update(project: Project) {
        api.updateProject(project.id, project.toDto())
        projectDao.upsert(project.toEntity())
    }

    suspend fun delete(projectId: String) {
        api.deleteProject(projectId)
        projectDao.deleteById(projectId)
    }
}

@Singleton
class FileRepository @Inject constructor(
    private val fileDao: FileDao,
    private val api: SupabaseApis
) {

    fun observeByProject(projectId: String): Flow<List<NexFile>> =
        fileDao.observeByProject(projectId).map { it.map { e -> e.toDomain() } }

    suspend fun refresh(projectId: String): List<NexFile> {
        val remote = api.listFiles(projectId)
        fileDao.upsertAll(remote.map { it.toDomain().toEntity() })
        return remote.map { it.toDomain() }
    }

    suspend fun save(file: NexFile): NexFile {
        val saved = api.upsertFile(file.toDto())
        val domain = saved.toDomain()
        fileDao.upsert(domain.toEntity())
        return domain
    }

    suspend fun delete(fileId: String) {
        api.deleteFile(fileId)
    }
}

@Singleton
class BuildRepository @Inject constructor(
    private val buildDao: BuildDao,
    private val api: SupabaseApis
) {

    fun observeByProject(projectId: String): Flow<List<Build>> =
        buildDao.observeByProject(projectId).map { it.map { e -> e.toDomain() } }

    suspend fun refresh(projectId: String): List<Build> {
        val remote = api.listBuilds(projectId)
        buildDao.upsertAll(remote.map { it.toDomain().toEntity() })
        return remote.map { it.toDomain() }
    }

    suspend fun create(projectId: String, buildType: String, userId: String): Build {
        val dto = BuildDto(
            id = java.util.UUID.randomUUID().toString(),
            project_id = projectId,
            build_type = buildType,
            status = "QUEUED",
            triggered_by = userId,
            created_at = com.nexide.utils.DateUtils.nowIso(),
            completed_at = null
        )
        val created = api.createBuild(dto)
        val domain = created.toDomain()
        buildDao.upsert(domain.toEntity())
        return domain
    }

    suspend fun updateStatus(buildId: String, status: String) {
        api.updateBuildStatus(buildId, status)
        val completedAt = if (status == "COMPLETED" || status == "FAILED" || status == "CANCELLED") {
            com.nexide.utils.DateUtils.nowIso()
        } else null
        buildDao.updateStatus(buildId, status, completedAt)
    }
}
