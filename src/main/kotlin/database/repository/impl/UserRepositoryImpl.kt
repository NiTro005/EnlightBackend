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
        UserEntity.new {
            this.name = name
            this.email = email
            this.password = password
        }.toUser()
    }

    override suspend fun delete(id: Int) = dbQuery {
        UserEntity.findById(id)?.let {
            it.delete()
            true
        } ?: false
    }

    override suspend fun findByEmail(email: String): User? = dbQuery {
        UserEntity.find { UserTable.email eq email }
            .firstOrNull()?.toUser()
    }

    override suspend fun getUserStreak(id: Int): UserStreak? = dbQuery {
        UserEntity.findById(id)
            ?.streak
            ?.toUserStreak()
    }

    override suspend fun changePassword(id: Int, newPassword: String) = dbQuery {
        val user = UserEntity.findById(id) ?: throw SQLException("User with id=$id not found")
        user.password = newPassword
    }

    override suspend fun changeName(id: Int, name: String): User = dbQuery {
        val user = UserEntity.findById(id) ?: throw SQLException("User with id=$id not found")

        user.name = name
        user.toUser()
    }
}