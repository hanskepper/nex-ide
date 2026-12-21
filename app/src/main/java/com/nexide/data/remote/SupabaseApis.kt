package com.nexide.data.remote

import com.nexide.data.model.Build
import com.nexide.data.model.NexFile
import com.nexide.data.model.Project
import com.nexide.data.model.User
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.Json

class SupabaseApis(private val supabase: SupabaseClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listProjects(ownerId: String): List<ProjectDto> {
        return supabase.from("projects")
            .select {
                filter {
                    eq("owner_id", ownerId)
                }
            }
            .decodeList<ProjectDto>()
    }

    suspend fun getProject(projectId: String): ProjectDto? {
        return supabase.from("projects")
            .select {
                filter {
                    eq("id", projectId)
                }
            }
            .decodeSingleOrNull<ProjectDto>()
    }

    suspend fun createProject(dto: ProjectDto): ProjectDto {
        return supabase.from("projects")
            .insert(dto)
            .decodeSingle<ProjectDto>()
    }

    suspend fun updateProject(projectId: String, dto: ProjectDto) {
        supabase.from("projects")
            .update(dto) {
                filter {
                    eq("id", projectId)
                }
            }
    }

    suspend fun deleteProject(projectId: String) {
        supabase.from("projects")
            .delete {
                filter {
                    eq("id", projectId)
                }
            }
    }

    suspend fun listFiles(projectId: String): List<FileDto> {
        return supabase.from("project_files")
            .select {
                filter {
                    eq("project_id", projectId)
                }
            }
            .decodeList<FileDto>()
    }

    suspend fun getFile(fileId: String): FileDto? {
        return supabase.from("project_files")
            .select {
                filter {
                    eq("id", fileId)
                }
            }
            .decodeSingleOrNull<FileDto>()
    }

    suspend fun upsertFile(dto: FileDto): FileDto {
        return supabase.from("project_files")
            .upsert(dto)
            .decodeSingle<FileDto>()
    }

    suspend fun deleteFile(fileId: String) {
        supabase.from("project_files")
            .delete {
                filter {
                    eq("id", fileId)
                }
            }
    }

    suspend fun listBuilds(projectId: String): List<BuildDto> {
        return supabase.from("builds")
            .select {
                filter {
                    eq("project_id", projectId)
                }
            }
            .decodeList<BuildDto>()
    }

    suspend fun getBuild(buildId: String): BuildDto? {
        return supabase.from("builds")
            .select {
                filter {
                    eq("id", buildId)
                }
            }
            .decodeSingleOrNull<BuildDto>()
    }

    suspend fun createBuild(dto: BuildDto): BuildDto {
        return supabase.from("builds")
            .insert(dto)
            .decodeSingle<BuildDto>()
    }

    suspend fun updateBuildStatus(buildId: String, status: String) {
        supabase.from("builds")
            .update({
                set("status", status)
            }) {
                filter {
                    eq("id", buildId)
                }
            }
    }

    suspend fun getProfile(userId: String): UserDto? {
        return supabase.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingleOrNull<UserDto>()
    }

    suspend fun updateProfile(userId: String, dto: UserDto) {
        supabase.from("profiles")
            .update(dto) {
                filter {
                    eq("id", userId)
                }
            }
    }
}
