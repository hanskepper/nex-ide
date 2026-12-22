package com.nexide.domain.usecase

import com.nexide.data.repository.BuildRepository
import javax.inject.Inject

class CancelBuildUseCase @Inject constructor(
    private val buildRepository: BuildRepository
) {
    suspend operator fun invoke(buildId: String): Result<Unit> {
        if (buildId.isBlank()) return Result.failure(Exception("Build id required"))
        return try {
            buildRepository.updateStatus(buildId, "CANCELLED")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
