package zouitel.neighborhood.repository.datasource

import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.repository.model.Mcp

interface McpDatasource {
    val observeAll: Flow<List<Mcp>>

    fun observe(id: String): Flow<Mcp?>

    fun upsert(mcp: Mcp)

    suspend fun delete(id: String)
}