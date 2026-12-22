package com.nexide.domain.usecase

import com.nexide.data.model.Project
import com.nexide.data.repository.ProjectRepository
import com.nexide.utils.ValidationUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    suspend operator fun invoke(
        ownerId: String,
        name: String,
        packageName: String?,
        projectType: String
    ): Result<Project> {
        val error = ValidationUtils.getProjectNameError(name)
        if (error != null) return Result.failure(Exception(error))

        val pkg = packageName ?: "com.nexide.${name.lowercase().replace(Regex("[^a-z0-9]"), "")}"
        val pkgError = ValidationUtils.getPackageNameError(pkg)
        if (pkgError != null) return Result.failure(Exception(pkgError))

        return try {
            val project = projectRepository.create(
                Project(
                    id = "",
                    ownerId = ownerId,
                    name = name,
                    packageName = pkg,
                    projectType = projectType
                )
            )
            Result.success(project)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetProjectsUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    fun observe(): Flow<List<Project>> = projectRepository.observeAll()

    suspend fun refresh(ownerId: String): Result<List<Project>> {
        return try {
            Result.success(projectRepository.refresh(ownerId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class DeleteProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    suspend operator fun invoke(projectId: String): Result<Unit> {
        return try {
            projectRepository.delete(projectId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class RenameProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository
) {
    suspend operator fun invoke(project: Project, newName: String): Result<Project> {
        val error = ValidationUtils.getProjectNameError(newName)
        if (error != null) return Result.failure(Exception(error))

        return try {
            val updated = project.copy(name = newName)
            projectRepository.update(updated)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
