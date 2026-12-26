package com.openjarvis.mcp

import com.openjarvis.llm.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MCPClient(
    val server: MCPServer
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    var isConnected: Boolean = false
        private set

    var availableTools: List<MCPTool> = emptyList()
        private set

    suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("${server.url}/tools")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    isConnected = false
                    return@withContext false
                }
                val body = response.body?.string() ?: return@withContext false
                val json = JSONObject(body)
                val toolsArray = json.optJSONArray("tools") ?: return@withContext false

                val tools = mutableListOf<MCPTool>()
                for (i in 0 until toolsArray.length()) {
                    val tool = toolsArray.getJSONObject(i)
                    tools.add(
                        MCPTool(
                            name = tool.getString("name"),
                            description = tool.optString("description", ""),
                            inputSchema = tool.optJSONObject("inputSchema")
                        )
                    )
                }
                availableTools = tools
                isConnected = true
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isConnected = false
            emptyList<MCPTool>()
            false
        }
    }

    suspend fun disconnect() {
        isConnected = false
        availableTools = emptyList()
    }

    @JvmName("checkIsConnected")
    fun isConnected(): Boolean = isConnected

    fun getToolCount(): Int = availableTools.size

    companion object {
        const val HTTP = "http"
        const val SSE = "sse"
    }

    suspend fun callTool(toolName: String, arguments: JSONObject): String = withContext(Dispatchers.IO) {
        if (!isConnected) {
            disconnect()
            return@withContext "Error: Not connected"
        }

        try {
            val requestBody = JSONObject().apply {
                put("jsonrpc", "2.0")
                put("id", 3)
                put("method", "tools/call")
                put("params", JSONObject().apply {
                    put("name", toolName)
                    put("arguments", arguments)
                })
            }.toString()

            val request = Request.Builder()
                .url(server.url)
                .post(
                    RequestBody.create(
                        "application/json".toMediaTypeOrNull(),
                        requestBody
                    )
                )
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                val json = JSONObject(body)

                if (json.has("error")) {
                    return@withContext "Error: ${json.getJSONObject("error").optString("message")}"
                }

                json.optJSONArray("result")
                    ?.optJSONObject(0)
                    ?.optString("content")
                    ?: "Tool executed"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Error: ${e.message}"
        }
    }
}

data class MCPServer(
    val id: String,
    val name: String,
    val url: String,
    val apiKey: String? = null,
    val enabled: Boolean = true
)

data class MCPTool(
    val name: String,
    val description: String,
    val inputSchema: JSONObject? = null
)

