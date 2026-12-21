package zouitel.neighborhood.assistant.mapper

import zouitel.neighborhood.assistant.model.Mcp
import zouitel.neighborhood.assistant.model.McpType
import zouitel.neighborhood.assistant.utils.JsonInstant
import kotlin.uuid.Uuid
import zouitel.neighborhood.domain.model.Mcp as OutMcp

class McpMapper {
    fun toDomain(mcp: Mcp): OutMcp {
        return OutMcp(
            id = JsonInstant.encodeToString(mcp.id),
            type = mcp.mcpType.name,
            commonOptions = JsonInstant.encodeToString(mcp.commonOptions),
            url = mcp.url
        )
    }

    fun fromDomain(mcp: OutMcp): Mcp {
        return Mcp(
            id = JsonInstant.decodeFromString<Uuid>(mcp.id),
            mcpType = McpType.valueOf(mcp.type),
            commonOptions = JsonInstant.decodeFromString(mcp.commonOptions),
            url = mcp.url
        )
    }
}