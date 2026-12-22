package com.nexide.domain.usecase

import com.nexide.data.model.Build
import com.nexide.data.repository.BuildRepository
import com.nexide.utils.Constants
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TriggerBuildUseCase @Inject constructor(
    private val buildRepository: BuildRepository
) {
    suspend operator fun invoke(
        projectId: String,
        buildType: String,
        userId: String
    ): Result<Build> {
        if (projectId.isBlank()) return Result.failure(Exception("Project id required"))
        if (buildType !in listOf(
                Constants.BUILD_TYPE_DEBUG,
                Constants.BUILD_TYPE_RELEASE,
                Constants.BUILD_TYPE_AAB
            )
        ) {
            return Result.failure(Exception("Invalid build type"))
        }
        return try {
            Result.success(buildRepository.create(projectId, buildType, userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class ObserveBuildUseCase @Inject constructor(
    private val buildRepository: BuildRepository
) {
    fun observe(projectId: String): Flow<List<Build>> =
        buildRepository.observeByProject(projectId)

    suspend fun refresh(projectId: String): Result<List<Build>> {
        return try {
            Result.success(buildRepository.refresh(projectId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class DownloadApkUseCase @Inject constructor(
    private val artifactRepository: com.nexide.data.repository.ArtifactRepository
) {
    suspend operator fun invoke(storagePath: String): Result<String> {
        val url = artifactRepository.signedUrl(storagePath)
        return if (url != null) Result.success(url)
        else Result.failure(Exception("Unable to create download URL"))
    }
}

class InstallApkUseCase @Inject constructor() {
    suspend operator fun invoke(apkPath: String): Result<Unit> {
        if (apkPath.isBlank()) return Result.failure(Exception("APK path required"))
        return Result.success(Unit)
    }
}
