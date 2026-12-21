package zouitel.neighborhood.assistant.ai.mcp

import android.content.Context
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import com.zouitel.oauth.CustomTabsOAuthAuthorizationLauncher
import com.zouitel.oauth.OAuthHttpClient
import com.zouitel.oauth.OAuthLoopbackCallbackServer
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.sse.SSE
import io.ktor.serialization.kotlinx.json.json
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.types.ImageContent
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import zouitel.neighborhood.assistant.files.ManagedFileScreenModel
import zouitel.neighborhood.assistant.files.saveUploadFromBytes
import okhttp3.OkHttpClient
import zouitel.neighborhood.ai.ui.UIMessagePart
import zouitel.neighborhood.assistant.AppScope
import zouitel.neighborhood.assistant.mapper.McpMapper
import zouitel.neighborhood.assistant.model.Assistant
import zouitel.neighborhood.assistant.model.Mcp
import zouitel.neighborhood.assistant.model.McpTool
import zouitel.neighborhood.assistant.utils.JsonInstant
import zouitel.neighborhood.domain.usecase.McpUseCase
import java.util.concurrent.TimeUnit
import kotlin.io.encoding.Base64
import kotlin.uuid.Uuid

/**
 * MCP 子系统的公共入口。
 *
 * 这里仅协调配置、OAuth、连接注册表与 UI 内容转换；单个服务器的连接状态机由
 * [McpSessionRegistry] 管理，OAuth 协议细节由 [McpOAuthCoordinator] 管理。
 */
class McpManager(
    private val _observe_: McpUseCase.Observe,
    private val upsertMcp: McpUseCase.Upsert,
    private val _observeAll_: McpUseCase.ObserveAll,
    private val appScope: AppScope,
    private val managedFileScreenModel: ManagedFileScreenModel,
    private val mapper: McpMapper
) {
    private val _observeAll = MutableStateFlow<List<Mcp?>>(emptyList())
    val observeAll = _observeAll.stateIn(
        appScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.MINUTES)
        .writeTimeout(120, TimeUnit.SECONDS)
        .followSslRedirects(true)
        .followRedirects(true)
        .build()

    private val httpClient = HttpClient(OkHttp) {
        engine {
            preconfigured = okHttpClient
        }
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
            })
        }
        install(SSE)
    }

    private val statusStore = McpStatusStore()
    private val oauthCallbackServer = OAuthLoopbackCallbackServer(
        port = MCP_OAUTH_CALLBACK_PORT,
        callbackPath = MCP_OAUTH_CALLBACK_PATH,
    )
    private val oauthCoordinator = McpOAuthCoordinator(
        appScope = appScope,
        oauthClient = OAuthHttpClient(okHttpClient),
        discoveryClient = McpOAuthDiscoveryClient(okHttpClient),
        callbackServer = oauthCallbackServer,
        authorizationLauncher = CustomTabsOAuthAuthorizationLauncher,
        updateStatus = statusStore::update,
        upsert = upsertMcp,
        mapper = mapper,
        _observe_ = _observe_
    )
    private val sessionRegistry = McpSessionRegistry(
        appScope = appScope,
        httpClient = httpClient,
        oauthCoordinator = oauthCoordinator,
        statusStore = statusStore,
        upsert = upsertMcp,
        mapper = mapper,
        _observe_ = _observe_
    )

    init {
//        appScope.launch {
//            settingsStore.settingsFlow
//                .map { settings -> settings.mcpServers }
//                .distinctUntilChanged()
//                .collect(sessionRegistry::reconcile)
//        }
        appScope.launch {
            _observeAll_().collect { configs ->
                _observeAll.value = configs.map { mapper.fromDomain(it ?: return@map null) }
            }
        }
    }

    val syncingStatus: StateFlow<Map<Uuid, McpStatus>>
        get() = statusStore.status

    fun getClient(config: Mcp): Client? = sessionRegistry.getClient(config.id)

    fun getStatus(config: Mcp): Flow<McpStatus> = sessionRegistry.getStatus(config.id)

    fun getAllAvailableTools(assistant: Assistant): List<Triple<Uuid, String, McpTool>> {
        return observeAll.value
            .filter { it?.commonOptions?.enable == true && it.id in assistant.mcpServers }
            .flatMap { server ->
                server?.commonOptions?.tools
                    ?.filter { tool -> tool.enable }
                    ?.map { tool -> Triple(server.id, server.commonOptions.name, tool) }
                    ?: emptyList()
            }
    }

    suspend fun callTool(serverId: Uuid, toolName: String, args: JsonObject): List<UIMessagePart> {
        val result = try {
            sessionRegistry.callTool(serverId, toolName, args)
        } catch (e: CancellationException) {
            throw e
        } catch (e: McpClientUnavailableException) {
            return listOf(UIMessagePart.Text("Failed to execute MCP tool: ${e.message ?: e.javaClass.name}"))
        }
        return result.content.map { content ->
            when (content) {
                is TextContent -> UIMessagePart.Text(content.text)
                is ImageContent -> convertImageContentToFilePart(content)
                else -> UIMessagePart.Text(JsonInstant.encodeToString(content))
            }
        }
    }

    suspend fun addClient(config: Mcp) = sessionRegistry.addClient(config)

    suspend fun removeClient(config: Mcp) = sessionRegistry.removeClient(config)

    suspend fun syncAll() = sessionRegistry.syncAll()

    fun startAuthorization(config: Mcp, context: Context) {
        oauthCoordinator.startAuthorization(config, context)
    }

    fun cancelAuthorization(config: Mcp) {
        oauthCoordinator.cancelAuthorization(config.id)
    }

    suspend fun clearAuthorization(config: Mcp) {
        val freshConfig = oauthCoordinator.clearAuthorization(config)
        sessionRegistry.addClient(freshConfig)
    }

    private suspend fun convertImageContentToFilePart(image: ImageContent): UIMessagePart.Image {
        val bytes = Base64.decode(image.data)
        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(image.mimeType) ?: "bin"
        val entity = managedFileScreenModel.saveUploadFromBytes(
            bytes = bytes,
            displayName = "mcp_image.$extension",
            mimeType = image.mimeType,
        )
        return UIMessagePart.Image(url = managedFileScreenModel.getFile(entity).toUri().toString())
    }
}
