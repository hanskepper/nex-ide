package com.nexide.data.repository

import com.nexide.data.remote.SupabaseManager
import javax.inject.Inject

class AuthRepository @Inject constructor() {
    suspend fun signIn(email: String, password: String) {
        SupabaseManager.client.auth.signInWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
            this.email = email
            this.password = password
        }
    }
}