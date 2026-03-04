package integration

import config.DatabaseConfig
import infrastructure.database.CourseTable
import infrastructure.database.CourseTypesTable
import infrastructure.database.DatabaseFactory
import infrastructure.database.ModuleProgressTable
import infrastructure.database.ModuleTable
import infrastructure.database.StreakTable
import infrastructure.database.UserCourseTable
import infrastructure.database.UserTable
import infrastructure.repository.user.UserRepositoryImpl
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class BaseRepositoryTest {

    @BeforeAll
    fun init() {
        val config = DatabaseConfig.development()
        DatabaseFactory.create(config, initializeSchema = true)
    }

    @BeforeEach
    abstract fun initializeSchema()
}