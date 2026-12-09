package domain.repository.user

import domain.model.user.User
import domain.model.user.UserStreak

interface UserRepository {
    suspend fun create(name: String, email: String, password: String) : User
    suspend fun findByEmail(email: String) : User?
    suspend fun delete(id: Int): Boolean
    suspend fun getUserStreak(id: Int): UserStreak?
    suspend fun changeName(id: Int, name: String) : User
    suspend fun changePassword(id: Int, newPassword: String)
}