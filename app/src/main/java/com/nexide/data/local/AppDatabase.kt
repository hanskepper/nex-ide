package com.nexide.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nexide.data.local.dao.*
import com.nexide.data.local.entity.*

@Database(
    entities = [ProjectEntity::class, FileEntity::class, BuildEntity::class, ArtifactEntity::class, UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun fileDao(): FileDao
    abstract fun buildDao(): BuildDao
    abstract fun userDao(): UserDao
}