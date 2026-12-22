package com.nexide.domain.usecase.auth

import com.nexide.data.model.User
import com.nexide.data.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank()) return Result.failure(Exception("Email required"))
        if (password.length < 8) return Result.failure(Exception("Password too short"))
        return authRepository.signInWithEmail(email, password)
    }
}

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank()) return Result.failure(Exception("Email required"))
        if (password.length < 8) return Result.failure(Exception("Password must be 8+ characters"))
        return authRepository.signUpWithEmail(email, password)
    }
}

class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.signOut()
    }
}

class ResetPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) return Result.failure(Exception("Email required"))
        return authRepository.resetPassword(email)
    }
}
