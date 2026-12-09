package infrastructure.database

import config.DatabaseConfig
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun create(databaseConfig: DatabaseConfig, initializeSchema: Boolean): Database {
        val dataSource = databaseConfig.createHikariDatasource()
        val database = databaseConfig.createExposedDatabase(dataSource)
        if (initializeSchema) {
            transaction {
                SchemaUtils.create(
                    UserTable,
                    CourseTable,
                    StreakTable,
                    UserCourseTable,
                    CourseTypesTable,
                    ModuleTable,
                    ModuleProgressTable,
                    PracticeTable
                )
            }
        }
        return database
    }

    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) {
            block()
        }
}