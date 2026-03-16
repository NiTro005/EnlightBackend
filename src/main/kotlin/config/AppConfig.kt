package config

data class AppConfig(
    val database: DatabaseConfig,
    val openRouter: OpenRouterClient
) {
    companion object {
        fun fromEnv(): AppConfig {
            val dotenv = System.getenv()
                return AppConfig(
                    database = DatabaseConfig(
                        url = dotenv["DB_URL"] ?:"jdbc:postgresql://localhost:5432/postgres",
                        driver = dotenv["DB_DRIVER"] ?: "org.postgresql.Driver",
                        username = dotenv["DB_USERNAME"] ?: "postgres",
                        password = dotenv["DB_PASSWORD"] ?: "postgres",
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
