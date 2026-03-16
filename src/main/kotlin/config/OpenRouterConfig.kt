package config


object OpenRouterConfig {

    val client: OpenRouterClient by lazy {
        OpenRouterClient(
            apiKey = System.getenv("OPENROUTER_API_KEY")
                ?: error("OPENROUTER_API_KEY not set"),
            model = "openai/gpt-4o-mini"
        )
    }
}