package application.dto.response.ai

import application.dto.request.ai.QueryOptimizerBody
import kotlinx.serialization.Serializable

@Serializable
data class QueryOptimizerResponse(
    val endpoint: String,
    val method: String,
    val headers: Map<String, String> = emptyMap(),
    val body: QueryOptimizerBody? = null
)