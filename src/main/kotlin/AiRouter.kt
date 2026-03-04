import AIPrompt.GoalAnalyzer
import dto.GoalAnalyzeRequest
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.aiRoutes(goalAnalyzer: GoalAnalyzer) {

    post("/api/ai/analyze-goal") {
        val request = call.receive<GoalAnalyzeRequest>()
        val result = goalAnalyzer.analyze(request.goalText)
        call.respond(result)
    }
}