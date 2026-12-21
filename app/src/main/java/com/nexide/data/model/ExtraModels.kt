package com.nexide.data.model

data class BuildLog(
    val id: String,
    val buildId: String,
    val logLevel: String = "INFO",
    val message: String = "",
    val createdAt: String = ""
)

data class Artifact(
    val id: String,
    val buildId: String,
    val fileName: String,
    val fileSize: Long? = null,
    val fileHash: String? = null,
    val storagePath: String,
    val createdAt: String = ""
)

data class SyncOp(
    val id: String,
    val projectId: String,
    val deviceId: String? = null,
    val operationType: String = "UPDATE",
    val filePath: String = "",
    val payload: String? = null,
    val createdAt: String = ""
)

data class User(
    val id: String,
    val email: String? = null,
    val username: String? = null,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val website: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class Notification(
    val id: String,
    val userId: String,
    val title: String = "",
    val message: String = "",
    val type: String = "INFO",
    val isRead: Boolean = false,
    val createdAt: String = ""
)
