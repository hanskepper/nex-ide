package com.nexide.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.nexide.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUser(): UserEntity?
}