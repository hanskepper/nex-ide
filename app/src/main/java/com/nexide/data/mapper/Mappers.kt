package com.nexide.data.mapper

import com.nexide.data.local.ArtifactEntity
import com.nexide.data.local.BuildEntity
import com.nexide.data.local.BuildLogEntity
import com.nexide.data.local.FileEntity
import com.nexide.data.local.NotificationEntity
import com.nexide.data.local.ProjectEntity
import com.nexide.data.local.SyncOpEntity
import com.nexide.data.local.UserEntity
import com.nexide.data.model.Artifact
import com.nexide.data.model.Build
import com.nexide.data.model.BuildLog
import com.nexide.data.model.NexFile
import com.nexide.data.model.Notification
import com.nexide.data.model.Project
import com.nexide.data.model.SyncOp
import com.nexide.data.model.User
import com.nexide.data.remote.BuildDto
import com.nexide.data.remote.FileDto
import com.nexide.data.remote.ProjectDto
import com.nexide.data.remote.UserDto

fun ProjectDto.toDomain() = Project(
    id = id,
    ownerId = owner_id,
    name = name,
    description = description,
    packageName = package_name,
    projectType = project_type ?: "COMPOSE_APP",
    createdAt = created_at ?: "",
    updatedAt = updated_at ?: ""
)

fun Project.toDto() = ProjectDto(
    id = id,
    owner_id = ownerId,
    name = name,
    description = description,
    package_name = packageName,
    project_type = projectType,
    created_at = createdAt,
    updated_at = updatedAt
)

fun Project.toEntity() = ProjectEntity(
    id = id,
    ownerId = ownerId,
    name = name,
    description = description,
    packageName = packageName,
    projectType = projectType,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ProjectEntity.toDomain() = Project(
    id = id,
    ownerId = ownerId,
    name = name,
    description = description,
    packageName = packageName,
    projectType = projectType,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun FileDto.toDomain() = NexFile(
    id = id,
    projectId = project_id,
    filePath = file_path,
    content = content,
    storagePath = storage_path,
    isDirectory = is_directory,
    createdAt = created_at ?: "",
    updatedAt = updated_at ?: ""
)

fun NexFile.toDto() = FileDto(
    id = id,
    project_id = projectId,
    file_path = filePath,
    content = content,
    storage_path = storagePath,
    is_directory = isDirectory,
    created_at = createdAt,
    updated_at = updatedAt
)

fun NexFile.toEntity() = FileEntity(
    id = id,
    projectId = projectId,
    filePath = filePath,
    content = content,
    storagePath = storagePath,
    isDirectory = isDirectory,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun FileEntity.toDomain() = NexFile(
    id = id,
    projectId = projectId,
    filePath = filePath,
    content = content,
    storagePath = storagePath,
    isDirectory = isDirectory,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BuildDto.toDomain() = Build(
    id = id,
    projectId = project_id,
    buildType = build_type ?: "DEBUG",
    status = status,
    triggeredBy = triggered_by,
    createdAt = created_at ?: "",
    completedAt = completed_at
)

fun Build.toDto() = BuildDto(
    id = id,
    project_id = projectId,
    build_type = buildType,
    status = status,
    triggered_by = triggeredBy,
    created_at = createdAt,
    completed_at = completedAt
)

fun Build.toEntity() = BuildEntity(
    id = id,
    projectId = projectId,
    buildType = buildType,
    status = status,
    triggeredBy = triggeredBy,
    createdAt = createdAt,
    completedAt = completedAt
)

fun BuildEntity.toDomain() = Build(
    id = id,
    projectId = projectId,
    buildType = buildType,
    status = status,
    triggeredBy = triggeredBy,
    createdAt = createdAt,
    completedAt = completedAt
)

fun BuildLogEntity.toDomain() = BuildLog(
    id = id,
    buildId = buildId,
    logLevel = logLevel,
    message = message,
    createdAt = createdAt
)

fun BuildLog.toEntity() = BuildLogEntity(
    id = id,
    buildId = buildId,
    logLevel = logLevel,
    message = message,
    createdAt = createdAt
)

fun ArtifactEntity.toDomain() = Artifact(
    id = id,
    buildId = buildId,
    fileName = fileName,
    fileSize = fileSize,
    fileHash = fileHash,
    storagePath = storagePath,
    createdAt = createdAt
)

fun Artifact.toEntity() = ArtifactEntity(
    id = id,
    buildId = buildId,
    fileName = fileName,
    fileSize = fileSize,
    fileHash = fileHash,
    storagePath = storagePath,
    createdAt = createdAt
)

fun SyncOpEntity.toDomain() = SyncOp(
    id = id,
    projectId = projectId,
    deviceId = deviceId,
    operationType = operationType,
    filePath = filePath,
    payload = payload,
    createdAt = createdAt
)

fun SyncOp.toEntity() = SyncOpEntity(
    id = id,
    projectId = projectId,
    deviceId = deviceId,
    operationType = operationType,
    filePath = filePath,
    payload = payload,
    createdAt = createdAt
)

fun UserDto.toDomain() = User(
    id = id,
    email = null,
    username = username,
    fullName = full_name,
    avatarUrl = avatar_url,
    website = website,
    createdAt = created_at ?: "",
    updatedAt = updated_at ?: ""
)

fun User.toDto() = UserDto(
    id = id,
    username = username,
    full_name = fullName,
    avatar_url = avatarUrl,
    website = website,
    created_at = createdAt,
    updated_at = updatedAt
)

fun User.toEntity() = UserEntity(
    id = id,
    email = email,
    username = username,
    fullName = fullName,
    avatarUrl = avatarUrl,
    website = website,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserEntity.toDomain() = User(
    id = id,
    email = email,
    username = username,
    fullName = fullName,
    avatarUrl = avatarUrl,
    website = website,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun NotificationEntity.toDomain() = Notification(
    id = id,
    userId = userId,
    title = title,
    message = message,
    type = type,
    isRead = isRead,
    createdAt = createdAt
)

fun Notification.toEntity() = NotificationEntity(
    id = id,
    userId = userId,
    title = title,
    message = message,
    type = type,
    isRead = isRead,
    createdAt = createdAt
)
