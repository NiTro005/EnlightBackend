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
import java.sql.SQLException
import java.util.Objects.hash

class UserRepositoryImpl: UserRepository {
    override suspend fun create(name: String, email: String, password: String): User = dbQuery {
        try {
            UserEntity.new {
                this.name = name
                this.email = email
                this.password = password
            }.toUser()
        } catch (e: SQLException) {
            throw e
        }
    }

    override suspend fun delete(id: Int) = dbQuery {
        try {
            UserEntity[id].delete()
            true
        } catch (e: Exception) { false }
    }

    override suspend fun findByEmail(email: String): User? = dbQuery {
        UserEntity.find { UserTable.email eq email }.firstOrNull()?.toUser()
    }

    override suspend fun getUserStreak(id: Int): UserStreak? = dbQuery {
        val user = UserEntity[id]
        user.streak?.toUserStreak()
    }

    override suspend fun changePassword(id: Int, newPassword: String) = dbQuery {
        UserEntity.findById(id)?.password = newPassword
    }

    override suspend fun changeName(
        id: Int,
        name: String): User = dbQuery {
        UserEntity.findById(id)?.name = name
        UserEntity[id].toUser()
    }
}