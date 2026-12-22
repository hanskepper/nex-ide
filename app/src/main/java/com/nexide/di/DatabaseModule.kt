package com.nexide.di

import android.content.Context
import androidx.room.Room
import com.nexide.data.local.AppDatabase
import com.nexide.data.local.ArtifactDao
import com.nexide.data.local.BuildDao
import com.nexide.data.local.BuildLogDao
import com.nexide.data.local.FileDao
import com.nexide.data.local.NotificationDao
import com.nexide.data.local.ProjectDao
import com.nexide.data.local.SyncOpDao
import com.nexide.data.local.UserDao
import com.nexide.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, Constants.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideProjectDao(db: AppDatabase): ProjectDao = db.projectDao()

    @Provides
    fun provideFileDao(db: AppDatabase): FileDao = db.fileDao()

    @Provides
    fun provideBuildDao(db: AppDatabase): BuildDao = db.buildDao()

    @Provides
    fun provideBuildLogDao(db: AppDatabase): BuildLogDao = db.buildLogDao()

    @Provides
    fun provideArtifactDao(db: AppDatabase): ArtifactDao = db.artifactDao()

    @Provides
    fun provideSyncOpDao(db: AppDatabase): SyncOpDao = db.syncOpDao()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideNotificationDao(db: AppDatabase): NotificationDao = db.notificationDao()
}
