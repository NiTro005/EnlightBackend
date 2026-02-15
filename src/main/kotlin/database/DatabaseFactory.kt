package database

import config.DatabaseConfig
import org.jetbrains.exposed.sql.Database

object DatabaseFactory {
    fun create(databaseConfig: DatabaseConfig): Database {
        val dataSource = databaseConfig.createHikariDatasource()
        return databaseConfig.createExposedDatabase(dataSource)
    }
}