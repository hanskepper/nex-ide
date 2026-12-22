package com.nexide.data.repository

import com.nexide.data.local.ArtifactDao
import com.nexide.data.local.BuildLogDao
import com.nexide.data.local.NotificationDao
import com.nexide.data.local.SyncOpDao
import com.nexide.data.local.UserDao
import com.nexide.data.mapper.toDomain
import com.nexide.data.mapper.toDto
import com.nexide.data.mapper.toEntity
import com.nexide.data.model.Artifact
import com.nexide.data.model.BuildLog
import com.nexide.data.model.Notification
import com.nexide.data.model.SyncOp
import com.nexide.data.model.User
import com.nexide.data.remote.StorageApis
import com.nexide.data.remote.SupabaseApis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val syncOpDao: SyncOpDao
) {
    fun observeByProject(projectId: String): Flow<List<SyncOp>> =
        syncOpDao.observeByProject(projectId).map { it.map { e -> e.toDomain() } }

    suspend fun enqueue(op: SyncOp) {
        syncOpDao.insert(op.toEntity())
    }

    suspend fun clear(projectId: String) {
        syncOpDao.deleteByProject(projectId)
    }
}

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    fun observeAll(): Flow<List<Notification>> =
        notificationDao.observeAll().map { it.map { e -> e.toDomain() } }

    fun observeUnread(): Flow<List<Notification>> =
        notificationDao.observeUnread().map { it.map { e -> e.toDomain() } }

    suspend fun add(notification: Notification) {
        notificationDao.insert(notification.toEntity())
    }

    suspend fun markAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun delete(id: String) {
        notificationDao.deleteById(id)
    }
}

@Singleton
class SigningKeyRepository @Inject constructor(
    private val storage: StorageApis
) {
    suspend fun uploadKeystore(
        userId: String,
        fileName: String,
        data: ByteArray
    ): String? = storage.uploadProjectFile(userId, "signing", fileName, data)
}

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val api: SupabaseApis
) {
    fun observeCurrent(): Flow<User?> =
        userDao.observeCurrent().map { it?.toDomain() }

    suspend fun refresh(userId: String): User? {
        val dto = api.getProfile(userId) ?: return null
        val domain = dto.toDomain()
        userDao.upsert(domain.toEntity())
        return domain
    }

    suspend fun save(user: User) {
        api.updateProfile(user.id, user.toDto())
        userDao.upsert(user.toEntity())
    }

    suspend fun clear() {
        userDao.clear()
    }
}

@Singleton
class BuildLogRepository @Inject constructor(
    private val buildLogDao: BuildLogDao
) {
    fun observeByBuild(buildId: String): Flow<List<BuildLog>> =
        buildLogDao.observeByBuild(buildId).map { it.map { e -> e.toDomain() } }

    suspend fun append(logs: List<BuildLog>) {
        buildLogDao.insertAll(logs.map { it.toEntity() })
    }
}

@Singleton
class ArtifactRepository @Inject constructor(
    private val artifactDao: ArtifactDao,
    private val storage: StorageApis
) {
    fun observeByBuild(buildId: String): Flow<List<Artifact>> =
        artifactDao.observeByBuild(buildId).map { it.map { e -> e.toDomain() } }

    suspend fun signedUrl(path: String): String? = storage.createArtifactSignedUrl(path)
}
