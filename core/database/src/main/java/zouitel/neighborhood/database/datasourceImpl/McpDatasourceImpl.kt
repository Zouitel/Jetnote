package zouitel.neighborhood.database.datasourceImpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import zouitel.neighborhood.database.dao.McpDao
import zouitel.neighborhood.database.mapper.McpMapper
import zouitel.neighborhood.repository.datasource.McpDatasource
import zouitel.neighborhood.repository.model.Mcp as OutMcp

class McpDatasourceImpl(
    private val dao: McpDao,
    private val mapper: McpMapper
): McpDatasource {
    override val observeAll: Flow<List<OutMcp>>
        get() = dao.observeAll.map { mapper.toRepo(it) }

    override fun observe(id: String): Flow<OutMcp?> {
        return dao.observe(id).map { mapper.toRepo(it) }
    }

    override fun upsert(mcp: OutMcp) {
        dao.upsert(mapper.fromRepo(mcp))
    }

    override suspend fun delete(id: String) {
        dao.delete(id)
    }
}