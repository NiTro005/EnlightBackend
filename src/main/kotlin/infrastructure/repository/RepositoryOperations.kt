package infrastructure.repository

import infrastructure.database.DatabaseFactory.dbQuery
import org.slf4j.Logger
import org.slf4j.LoggerFactory

abstract class RepositoryOperations {
    val log: Logger = LoggerFactory.getLogger(this.javaClass)

    protected suspend fun<T> safeQuery(operation: String, block: suspend () -> T): T =
        runCatching {
            dbQuery { block() }
        }.onFailure {
            log.error("Database error in operation $operation: ${it.message}", it)
        }.onSuccess {
            log.debug("Successfully executed operation $operation")
        }.getOrThrow()
}