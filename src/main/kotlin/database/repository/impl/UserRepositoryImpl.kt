package database.repository.impl

import database.DatabaseFactory.dbQuery
import database.StreakEntity
import database.UserEntity
import database.UserTable
import database.repository.interfaces.UserRepository
import models.user.User
import models.user.UserStreak
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import utils.toUser
import utils.toUserStreak
import java.util.Objects.hash

class UserRepositoryImpl: UserRepository {
    override suspend fun create(name: String, email: String, password: String): User {
        return UserEntity.new {
            this.name = name
            this.email = email
            this.password = BCrypt.hashpw(password, BCrypt.gensalt())
        }.toUser()
    }

    override suspend fun delete(id: Int) {
        UserEntity[id].delete()
    }

    override suspend fun findByEmail(email: String): User? {
        return UserEntity.find { UserTable.email eq email }.firstOrNull()?.toUser()
    }

    override suspend fun getUserStreak(id: Int): UserStreak? {
        val user = UserEntity[id]
        return user.streak?.toUserStreak()
    }

    override suspend fun changePassword(id: Int, newPassword: String) {
        TODO("Not yet implemented")
    }

    override suspend fun updateProfile(name: String, email: String, password: String): User {
        TODO("Not yet implemented")
    }
}