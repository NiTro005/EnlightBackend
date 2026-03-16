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
                return AppConfig(
                    database = DatabaseConfig(
                        url = requireEnv(dotenv, "DB_URL"),
                        driver = requireEnv(dotenv, "DB_DRIVER"),
                        username = requireEnv(dotenv, "DB_USERNAME"),
                        password = requireEnv(dotenv, "DB_PASSWORD"),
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
