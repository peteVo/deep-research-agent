import okhttp3.*
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import com.fasterxml.jackson.module.kotlin.*
import java.io.IOException
import java.io.File

object DeepResearchAgent {
    private const val API_KEY = "ADD YOUR API KEY"
    private const val MODEL = "gpt-4"
    private const val ENDPOINT = "https://api.openai.com/v1/chat/completions"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val mapper = jacksonObjectMapper()

    fun query(prompt: String, callback: (String?, TokenUsage?) -> Unit) {
        val body = mapper.writeValueAsString(
            mapOf(
                "model" to MODEL,
                "messages" to listOf(mapOf("role" to "user", "content" to prompt))
            )
        )

        val requestBody = body.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(ENDPOINT)
            .addHeader("Authorization", "Bearer $API_KEY")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                println("Error: ${e.message}")
                logToFile(prompt, "Error: ${e.message}", null)
                callback(null, null)
            }

            override fun onResponse(call: Call, response: Response) {
                val raw = response.body?.string()
                println("Raw response:\n$raw")

                val json = mapper.readTree(raw)
                val reply = json["choices"]?.get(0)?.get("message")?.get("content")?.asText()

                val usage = json["usage"]
                val tokenUsage = TokenUsage(
                    prompt = usage?.get("prompt_tokens")?.asInt(),
                    completion = usage?.get("completion_tokens")?.asInt(),
                    total = usage?.get("total_tokens")?.asInt()
                )

                callback(reply, tokenUsage)
                logToFile(prompt, reply, tokenUsage)
            }
        })
    }

    private fun logToFile(prompt: String, response: String?, usage: TokenUsage?) {
        val logEntry = buildString {
            appendLine("Q: $prompt")
            appendLine("A: ${response ?: "No response"}")
            if (usage != null) {
                appendLine("Token usage: prompt=${usage.prompt}, completion=${usage.completion}, total=${usage.total}")
            }
            appendLine()
        }
        File("agent_log.txt").appendText(logEntry)
    }
}

data class TokenUsage(val prompt: Int?, val completion: Int?, val total: Int?)

fun main(args: Array<String>) {
    val prompt = args.joinToString(" ").trim()
    if (prompt.isEmpty()) {
        println("No prompt provided. Usage: java -jar deep-research-agent.jar <your question>")
        return
    }

    DeepResearchAgent.query(prompt) { result, usage ->
        println("\nAgent Response:\n$result")
        println("Token usage: prompt=${usage?.prompt}, completion=${usage?.completion}, total=${usage?.total}")
    }

    Thread.sleep(5000) // Wait for async response
}