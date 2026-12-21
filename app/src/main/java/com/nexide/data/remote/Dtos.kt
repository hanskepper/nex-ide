package com.nexide.data.remote

data class ProjectDto(
    val id: String,
    val owner_id: String,
    val name: String,
    val description: String? = null,
    val package_name: String? = null,
    val project_type: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)

data class FileDto(
    val id: String,
    val project_id: String,
    val file_path: String,
    val content: String? = null,
    val storage_path: String? = null,
    val is_directory: Boolean = false,
    val created_at: String? = null,
    val updated_at: String? = null
)

data class BuildDto(
    val id: String,
    val project_id: String,
    val build_type: String? = null,
    val status: String = "QUEUED",
    val triggered_by: String? = null,
    val created_at: String? = null,
    val completed_at: String? = null
)

data class UserDto(
    val id: String,
    val username: String? = null,
    val full_name: String? = null,
    val avatar_url: String? = null,
    val website: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)
