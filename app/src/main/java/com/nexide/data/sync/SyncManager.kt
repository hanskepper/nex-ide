package com.nexide.data.sync

import com.nexide.data.model.SyncOp
import com.nexide.data.repository.SyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val syncRepository: SyncRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun enqueueOperation(op: SyncOp) {
        scope.launch {
            syncRepository.enqueue(op)
        }
    }

    fun clearOperations(projectId: String) {
        scope.launch {
            syncRepository.clear(projectId)
        }
    }
}
