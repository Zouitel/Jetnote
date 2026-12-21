package zouitel.neighborhood.repository.mapper

import zouitel.neighborhood.repository.model.Mcp
import kotlin.uuid.Uuid
import zouitel.neighborhood.domain.model.Mcp as OutMcp

class McpMapper {
    fun toDomain(mcps: List<Mcp>) = mcps.map { toDomain(it) }

    fun toDomain(mcp: Mcp?): OutMcp {
        return OutMcp(
            id = mcp?.id ?: "",
            type = mcp?.type ?: "",
            commonOptions = mcp?.commonOptions ?: "",
            url = mcp?.url ?: ""
        )
    }

    fun fromDomain(mcp: OutMcp): Mcp {
        return Mcp(
            id = mcp.id,
            type = mcp.type,
            commonOptions = mcp.commonOptions,
            url = mcp.url
        )
    }
}