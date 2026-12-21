package com.nexide.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        FileEntity::class,
        BuildEntity::class,
        BuildLogEntity::class,
        ArtifactEntity::class,
        SyncOpEntity::class,
        UserEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun fileDao(): FileDao
    abstract fun buildDao(): BuildDao
    abstract fun buildLogDao(): BuildLogDao
    abstract fun artifactDao(): ArtifactDao
    abstract fun syncOpDao(): SyncOpDao
    abstract fun userDao(): UserDao
    abstract fun notificationDao(): NotificationDao
}
