package com.nexide.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val description: String? = null,
    val packageName: String? = null,
    val projectType: String = "COMPOSE_APP",
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Entity(tableName = "project_files")
data class FileEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val filePath: String,
    val content: String? = null,
    val storagePath: String? = null,
    val isDirectory: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Entity(tableName = "builds")
data class BuildEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val buildType: String = "DEBUG",
    val status: String = "QUEUED",
    val triggeredBy: String? = null,
    val createdAt: String = "",
    val completedAt: String? = null
)

@Entity(tableName = "build_logs")
data class BuildLogEntity(
    @PrimaryKey val id: String,
    val buildId: String,
    val logLevel: String = "INFO",
    val message: String = "",
    val createdAt: String = ""
)

@Entity(tableName = "artifacts")
data class ArtifactEntity(
    @PrimaryKey val id: String,
    val buildId: String,
    val fileName: String,
    val fileSize: Long? = null,
    val fileHash: String? = null,
    val storagePath: String,
    val createdAt: String = ""
)

@Entity(tableName = "sync_ops")
data class SyncOpEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val deviceId: String? = null,
    val operationType: String = "UPDATE",
    val filePath: String = "",
    val payload: String? = null,
    val createdAt: String = ""
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String? = null,
    val username: String? = null,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val website: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String = "",
    val message: String = "",
    val type: String = "INFO",
    val isRead: Boolean = false,
    val createdAt: String = ""
)
