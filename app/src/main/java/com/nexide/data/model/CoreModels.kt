package com.nexide.data.model

data class Project(
    val id: String,
    val ownerId: String,
    val name: String,
    val description: String? = null,
    val packageName: String? = null,
    val projectType: String = "COMPOSE_APP",
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class NexFile(
    val id: String,
    val projectId: String,
    val filePath: String,
    val content: String? = null,
    val storagePath: String? = null,
    val isDirectory: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class Build(
    val id: String,
    val projectId: String,
    val buildType: String = "DEBUG",
    val status: String = "QUEUED",
    val triggeredBy: String? = null,
    val createdAt: String = "",
    val completedAt: String? = null
)

enum class BuildStatus {
    QUEUED,
    PREPARING,
    BUILDING,
    VERIFYING,
    COMPLETED,
    FAILED,
    CANCELLED
}
