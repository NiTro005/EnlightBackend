package config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.TransactionManager
import java.sql.Connection

data class DatabaseConfig(
    val url: String,
    val username: String,
    val password: String,
    val driver: String,
    val maxPoolSize: Int,
    val isolationLevel: Int = Connection.TRANSACTION_READ_COMMITTED
) {
    fun createHikariDatasource(): HikariDataSource {
        val datasource = HikariConfig().apply {
            jdbcUrl = this@DatabaseConfig.url
            username = this@DatabaseConfig.username
            password = this@DatabaseConfig.password
            maximumPoolSize = this@DatabaseConfig.maxPoolSize
            minimumIdle = minOf(this@DatabaseConfig.maxPoolSize, 2)
            initializationFailTimeout = -1
            connectionTimeout = 30_000
            validationTimeout = 5_000
            driverClassName = driver
        }
        return HikariDataSource(datasource)
    }

    fun createExposedDatabase(dataSource: HikariDataSource): Database {
        val database = Database.connect(dataSource)
        TransactionManager.manager.defaultIsolationLevel = isolationLevel
        return database
    }

    companion object {
        fun development(): DatabaseConfig {
            return DatabaseConfig(
                url = "jdbc:h2:mem:devdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
                username = "sa",
                password = "",
                driver = "org.h2.Driver",
                maxPoolSize = 5,
                isolationLevel = Connection.TRANSACTION_READ_COMMITTED
            )
        }
    }
}
