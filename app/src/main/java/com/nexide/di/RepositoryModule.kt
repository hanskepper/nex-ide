package com.nexide.di

import com.nexide.data.remote.StorageApis
import com.nexide.data.remote.SupabaseApis
import com.nexide.data.repository.ArtifactRepository
import com.nexide.data.repository.AuthRepository
import com.nexide.data.repository.BuildLogRepository
import com.nexide.data.repository.BuildRepository
import com.nexide.data.repository.FileRepository
import com.nexide.data.repository.NotificationRepository
import com.nexide.data.repository.ProjectRepository
import com.nexide.data.repository.SigningKeyRepository
import com.nexide.data.repository.SyncRepository
import com.nexide.data.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        supabase: SupabaseClient,
        userRepository: UserRepository
    ): AuthRepository = AuthRepository(supabase, userRepository)

    @Provides
    @Singleton
    fun provideSupabaseApis(supabase: SupabaseClient): SupabaseApis =
        SupabaseApis(supabase)

    @Provides
    @Singleton
    fun provideStorageApis(supabase: SupabaseClient): StorageApis =
        StorageApis(supabase)

    @Provides
    @Singleton
    fun provideSigningKeyRepository(storage: StorageApis): SigningKeyRepository =
        SigningKeyRepository(storage)

    @Provides
    @Singleton
    fun provideArtifactRepository(
        artifactDao: com.nexide.data.local.ArtifactDao,
        storage: StorageApis
    ): ArtifactRepository = ArtifactRepository(artifactDao, storage)
}
