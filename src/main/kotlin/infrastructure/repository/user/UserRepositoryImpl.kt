package infrastructure.repository.user

import domain.model.user.User
import domain.model.user.UserStreak
import domain.repository.user.UserRepository
import infrastructure.database.DatabaseFactory
import infrastructure.database.StreakEntity
import infrastructure.database.UserEntity
import infrastructure.database.UserTable
import infrastructure.database.mappers.toUser
import infrastructure.database.mappers.toUserStreak
import infrastructure.repository.RepositoryOperations
import java.sql.SQLException

class UserRepositoryImpl: RepositoryOperations(), UserRepository {
    override suspend fun create(name: String, email: String, password: String): User =
        safeQuery("create user $name with email :$email"){
        val user = UserEntity.Companion.new {
            this.name = name
            this.email = email
            this.password = password
        }
        StreakEntity.Companion.new {
            this.user = user
        }
        user.toUser()
    }

    override suspend fun delete(id: Int) =
        safeQuery("delete user with id :id") {
        UserEntity.Companion.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

    override suspend fun findByEmail(email: String): User? =
        safeQuery("get user by email $email") {
        UserEntity.Companion.find { UserTable.email eq email }
            .firstOrNull()?.toUser()
    }

    override suspend fun getUserStreak(id: Int): UserStreak? =
        safeQuery("get user streak for user with id $id") {
        UserEntity.Companion.findById(id)
            ?.streak
            ?.toUserStreak()
    }

    override suspend fun changePassword(id: Int, newPassword: String) =
        safeQuery("change password for user with id $id") {
        val user = UserEntity.Companion.findById(id) ?: throw SQLException("User with id=$id not found")
        user.password = newPassword
    }

    override suspend fun changeName(id: Int, name: String): User =
        safeQuery("change name for user with id $id") {
        val user = UserEntity.Companion.findById(id) ?: throw SQLException("User with id=$id not found")

        user.name = name
        user.toUser()
    }
}