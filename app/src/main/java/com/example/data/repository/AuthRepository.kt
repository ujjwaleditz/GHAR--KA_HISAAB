package com.example.data.repository

import com.example.data.UserPreferences
import com.example.data.dao.UserDao
import com.example.data.entity.User
import com.example.util.PasswordUtils
import kotlinx.coroutines.flow.Flow

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) {
    fun getActiveUserId(): Long = userPreferences.activeUserId

    fun getActiveUserFlow(): Flow<User?> {
        val activeId = userPreferences.activeUserId
        return userDao.getUserByIdFlow(activeId)
    }

    suspend fun register(fullName: String, email: String, password: String): AuthResult {
        val trimmedEmail = email.trim().lowercase()
        if (fullName.isBlank()) return AuthResult.Error("Full Name is required")
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) return AuthResult.Error("Valid email address is required")
        if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters")

        val existing = userDao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            return AuthResult.Error("Account with this email already exists")
        }

        val passwordHash = PasswordUtils.hashPassword(password)
        val user = User(
            fullName = fullName.trim(),
            email = trimmedEmail,
            passwordHash = passwordHash
        )

        return try {
            val id = userDao.insertUser(user)
            val insertedUser = user.copy(userId = id)
            userPreferences.activeUserId = id
            AuthResult.Success(insertedUser)
        } catch (e: Exception) {
            AuthResult.Error("Failed to create account: ${e.localizedMessage}")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val trimmedEmail = email.trim().lowercase()
        if (trimmedEmail.isBlank()) return AuthResult.Error("Email is required")
        if (password.isBlank()) return AuthResult.Error("Password is required")

        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return AuthResult.Error("No account found with this email")

        if (!PasswordUtils.verifyPassword(password, user.passwordHash)) {
            return AuthResult.Error("Incorrect password")
        }

        userPreferences.activeUserId = user.userId
        return AuthResult.Success(user)
    }

    fun logout() {
        userPreferences.clearSession()
    }
}
