package com.nexide.domain.usecase

import com.nexide.data.model.NexFile
import com.nexide.data.repository.FileRepository
import com.nexide.utils.DateUtils
import com.nexide.utils.ValidationUtils
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class GetFileUseCase @Inject constructor(
    private val fileRepository: FileRepository
) {
    fun observeByProject(projectId: String): Flow<List<NexFile>> =
        fileRepository.observeByProject(projectId)

    suspend fun refresh(projectId: String): Result<List<NexFile>> {
        return try {
            Result.success(fileRepository.refresh(projectId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class SaveFileUseCase @Inject constructor(
    private val fileRepository: FileRepository
) {
    suspend operator fun invoke(file: NexFile): Result<NexFile> {
        if (!ValidationUtils.isValidFileName(file.filePath.substringAfterLast('/'))) {
            return Result.failure(Exception("Invalid file name"))
        }
        return try {
            val now = DateUtils.nowIso()
            val updated = file.copy(
                id = file.id.ifBlank { UUID.randomUUID().toString() },
                updatedAt = now,
                createdAt = file.createdAt.ifBlank { now }
            )
            Result.success(fileRepository.save(updated))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class ListFilesUseCase @Inject constructor(
    private val fileRepository: FileRepository
) {
    fun observe(projectId: String): Flow<List<NexFile>> =
        fileRepository.observeByProject(projectId)
}
