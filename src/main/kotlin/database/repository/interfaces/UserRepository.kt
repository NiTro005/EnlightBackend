package database.repository.interfaces

import models.user.User
import models.user.UserStreak

interface UserRepository {
    suspend fun create(name: String, email: String, password: String) : User
    suspend fun findByEmail(email: String) : User?
    suspend fun delete(id: Int)
    suspend fun getUserStreak(id: Int): UserStreak?
    suspend fun updateProfile(name: String, email: String, password: String) : User
    suspend fun changePassword(id: Int, newPassword: String)
}