package com.nexide.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlin.time.Duration.Companion.seconds

class StorageApis(private val supabase: SupabaseClient) {

    suspend fun uploadProjectFile(
        userId: String,
        projectId: String,
        fileName: String,
        data: ByteArray
    ): String? {
        val path = "$userId/$projectId/$fileName"
        return try {
            supabase.storage.from("nex-projects").upload(
                path = path,
                data = data,
                upsert = true
            )
            path
        } catch (e: Exception) {
            null
        }
    }

    suspend fun downloadProjectFile(path: String): ByteArray? {
        return try {
            supabase.storage.from("nex-projects").downloadAuthenticated(path)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteProjectFile(path: String): Boolean {
        return try {
            supabase.storage.from("nex-projects").delete(path)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun createArtifactSignedUrl(
        path: String,
        expiresInSeconds: Int = 300
    ): String? {
        return try {
            supabase.storage.from("nex-artifacts")
                .createSignedUrl(path, expiresInSeconds.seconds)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun uploadAvatar(
        userId: String,
        fileName: String,
        data: ByteArray
    ): String? {
        val path = "$userId/$fileName"
        return try {
            supabase.storage.from("nex-avatars").upload(
                path = path,
                data = data,
                upsert = true
            )
            path
        } catch (e: Exception) {
            null
        }
    }

    fun publicAvatarUrl(path: String): String {
        return supabase.storage.from("nex-avatars").publicUrl(path)
    }
}
