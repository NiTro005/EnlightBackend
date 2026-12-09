package config

data class AppConfig(
    val database: DatabaseConfig,
    val openRouter: OpenRouterClient
) {
    companion object {
        private fun requireEnv(dotenv: Map<String, String>, key: String): String {
            val value = dotenv[key]?.trim()
            require(!value.isNullOrBlank()) { "$key is missing or empty" }
            return value
        }


        fun fromEnv(): AppConfig {
            val dotenv = System.getenv()
            val rawDbUrl = requireEnv(dotenv, "DATABASE_URL")

            val uri = java.net.URI(rawDbUrl)
            val userInfo = uri.userInfo?.split(":", limit = 2)
                ?: error("DATABASE_URL must contain username and password")

            val username = userInfo.getOrNull(0)?.takeIf { it.isNotBlank() }
                ?: error("DATABASE_URL username is missing")
            val password = userInfo.getOrNull(1)?.takeIf { it.isNotBlank() }
                ?: error("DATABASE_URL password is missing")
            val port = if (uri.port == -1) 5432 else uri.port

            val query = uri.query.orEmpty()
            val sslMode = dotenv["DB_SSL_MODE"]?.trim()?.ifBlank { "require" } ?: "require"
            val jdbcQuery = when {
                query.contains("sslmode=", ignoreCase = true) -> query
                query.isBlank() -> "sslmode=$sslMode"
                else -> "$query&sslmode=$sslMode"
            }

            val jdbcUrl = "jdbc:postgresql://${uri.host}:$port${uri.path}?$jdbcQuery"
                return AppConfig(
                    database = DatabaseConfig(
                        url = jdbcUrl,
                        driver = "org.postgresql.Driver",
                        username = username,
                        password = password,
                        maxPoolSize = dotenv["DB_MAX_POOL_SIZE"]?.toInt() ?: 10,
                    ),
                    openRouter = OpenRouterClient(
                        apiKey = dotenv["OPENROUTER_API_KEY"]
                            ?: error("OPENROUTER_API_KEY not set"),
                        model = "openai/gpt-4o-mini"
                    )
                )
        }
    }
}
