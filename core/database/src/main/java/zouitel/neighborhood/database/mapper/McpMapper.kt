package zouitel.neighborhood.database.mapper

import zouitel.neighborhood.database.model.Link
import zouitel.neighborhood.database.model.Mcp
import zouitel.neighborhood.repository.model.Mcp as OutMcp

class McpMapper {
    fun toRepo(mcps: List<Mcp>) = mcps.map { toRepo(it) }

    fun toRepo(mcp: Mcp?): OutMcp {
        return OutMcp(
            id = mcp?.id ?: "",
            type = mcp?.type ?: "",
            commonOptions = mcp?.commonOptions ?: "",
            url = mcp?.url ?: ""
        )
    }

    fun fromRepo(mcp: OutMcp): Mcp {
        return Mcp(
            id = mcp.id,
            type = mcp.type,
            commonOptions = mcp.commonOptions,
            url = mcp.url
        )
    }
}