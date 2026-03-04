package integration

import domain.repository.user.UserRepository
import infrastructure.database.ModuleProgressTable
import infrastructure.database.StreakTable
import infrastructure.database.UserCourseTable
import infrastructure.database.UserTable
import infrastructure.repository.user.UserRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.sql.SQLException

class UserRepositoryTest : BaseRepositoryTest() {

    private val repository: UserRepository = UserRepositoryImpl()

    @BeforeEach
    override fun initializeSchema() {
        transaction {
            ModuleProgressTable.deleteAll()
            UserCourseTable.deleteAll()
            StreakTable.deleteAll()
            UserTable.deleteAll()
        }
    }

    @Test
    fun `should create user and streak`() = runBlocking {
        val user = repository.create(
            name = "Alex",
            email = "alex@test.com",
            password = "1234"
        )

        assertEquals("Alex", user.name)
        assertEquals("alex@test.com", user.email)

        val streak = repository.getUserStreak(user.id)
        assertNotNull(streak)
    }

    @Test
    fun `should find user by email`() = runBlocking {
        repository.create("Alex", "alex@test.com", "1234")

        val found = repository.findByEmail("alex@test.com")

        assertNotNull(found)
        assertEquals("Alex", found!!.name)
    }

    @Test
    fun `should return null if email not found`() = runBlocking {
        val result = repository.findByEmail("none@test.com")
        assertNull(result)
    }

    @Test
    fun `should change password`() = runBlocking {
        val user = repository.create("Alex", "alex@test.com", "1234")

        repository.changePassword(user.id, "newpass")

        val updated = repository.findByEmail("alex@test.com")
        assertNotNull(updated)
    }

    @Test
    fun `should change name`() = runBlocking {
        val user = repository.create("Alex", "alex@test.com", "1234")

        val updated = repository.changeName(user.id, "Bob")

        assertEquals("Bob", updated.name)
    }

    @Test
    fun `should delete user`() = runBlocking {
        val user = repository.create("Alex", "alex@test.com", "1234")

        val deleted = repository.delete(user.id)
        assertTrue(deleted)

        val found = repository.findByEmail("alex@test.com")
        assertNull(found)
    }

    @Test
    fun `should return false when deleting non existing user`() = runBlocking {
        val result = repository.delete(9999)
        assertFalse(result)
    }

    @Test
    fun `should throw exception when changing password for missing user`(): Unit = runBlocking {
        assertThrows(SQLException::class.java) {
            runBlocking {
                repository.changePassword(9999, "newpass")
            }
        }
    }

    @Test
    fun `should throw exception when creating user with duplicate email`(): Unit = runBlocking {
        repository.create("Alex", "alex@test.com", "1234")

        assertThrows(SQLException::class.java) {
            runBlocking {
                repository.create("Bob", "alex@test.com", "5678")
            }
        }
    }


    @Test
    fun `should throw exception when changing name for missing user`(): Unit = runBlocking {
        assertThrows(SQLException::class.java) {
            runBlocking {
                repository.changeName(9999, "Bob")
            }
        }
    }

    @Test
    fun `should remove streak after user deletion`() = runBlocking {
        val user = repository.create("Alex", "alex@test.com", "1234")
        repository.delete(user.id)

        val streak = repository.getUserStreak(user.id)
        assertNull(streak)
    }
}