package zouitel.neighborhood.assistant.model

import kotlinx.serialization.Serializable
import zouitel.neighborhood.ai.core.InputSchema
import kotlin.uuid.Uuid

@Serializable
data class Mcp(
    val id: Uuid = Uuid.random(),
    val mcpType: McpType = McpType.SSE,
    val commonOptions: McpCommonOptions = McpCommonOptions(),
    val url: String = ""
) {
    fun clone(
        id: Uuid = this.id,
        commonOptions: McpCommonOptions = this.commonOptions
    ): Mcp {
        return copy(id = id, commonOptions = commonOptions)
    }
}

@Serializable
enum class McpType { SSE, HTTP }

@Serializable
data class McpCommonOptions(
    val enable: Boolean = true,
    val name: String = "",
    val headers: List<Pair<String, String>> = emptyList(),
    val tools: List<McpTool> = emptyList(),
    val oauth: McpOAuthState? = null,
)

@Serializable
data class McpTool(
    val enable: Boolean = true,
    val name: String = "",
    val description: String? = null,
    val inputSchema: InputSchema? = null,
    val needsApproval: Boolean = false
)

@Serializable
data class McpOAuthState(
    val enabled: Boolean = false,
    val clientId: String? = null,
    val clientSecret: String? = null,
    val authorizationEndpoint: String? = null,
    val tokenEndpoint: String? = null,
    val registrationEndpoint: String? = null,
    val redirectUri: String? = null,
    val scope: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: Long = 0L
)
