package com.nexide.domain.usecase

import com.nexide.data.model.SyncOp
import com.nexide.data.repository.SyncRepository
import com.nexide.data.sync.SyncManager
import com.nexide.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class SyncProjectUseCase @Inject constructor(
    private val syncRepository: SyncRepository,
    private val syncManager: SyncManager
) {
    fun observe(projectId: String): Flow<List<SyncOp>> =
        syncRepository.observeByProject(projectId)

    suspend operator fun invoke(
        projectId: String,
        operationType: String,
        filePath: String,
        payload: String?
    ): Result<Unit> {
        return try {
            val op = SyncOp(
                id = UUID.randomUUID().toString(),
                projectId = projectId,
                operationType = operationType,
                filePath = filePath,
                payload = payload,
                createdAt = DateUtils.nowIso()
            )
            syncManager.enqueueOperation(op)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clear(projectId: String): Result<Unit> {
        return try {
            syncManager.clearOperations(projectId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class ResolveConflictUseCase @Inject constructor(
    private val syncManager: SyncManager
) {
    suspend operator fun invoke(
        projectId: String,
        filePath: String,
        resolution: String
    ): Result<Unit> {
        if (resolution != "LOCAL" && resolution != "REMOTE") {
            return Result.failure(Exception("Resolution must be LOCAL or REMOTE"))
        }
        return try {
            syncManager.enqueueOperation(
                SyncOp(
                    id = UUID.randomUUID().toString(),
                    projectId = projectId,
                    operationType = "UPDATE",
                    filePath = filePath,
                    payload = "{\"resolution\":\"$resolution\"}",
                    createdAt = DateUtils.nowIso()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
