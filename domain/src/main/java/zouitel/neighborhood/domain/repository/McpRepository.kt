package zouitel.neighborhood.domain.repository

import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.domain.model.Mcp

interface McpRepository {
    val observeAll: Flow<List<Mcp>>

    fun observe(id: String): Flow<Mcp?>

    fun upsert(mcp: Mcp)

    suspend fun delete(id: String)
}