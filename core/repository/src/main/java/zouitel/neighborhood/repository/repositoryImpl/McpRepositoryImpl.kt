package zouitel.neighborhood.repository.repositoryImpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import zouitel.neighborhood.domain.model.Mcp
import zouitel.neighborhood.domain.repository.McpRepository
import zouitel.neighborhood.repository.datasource.McpDatasource
import zouitel.neighborhood.repository.mapper.McpMapper

class McpRepositoryImpl(
    private val datasource: McpDatasource,
    private val mapper: McpMapper
): McpRepository {
    override val observeAll: Flow<List<Mcp>>
        get() = datasource.observeAll.map { mapper.toDomain(it) }

    override fun observe(id: String): Flow<Mcp?> {
        return datasource.observe(id).map { mapper.toDomain(it) }
    }

    override fun upsert(mcp: Mcp) {
        datasource.upsert(mapper.fromDomain(mcp))
    }

    override suspend fun delete(id: String) {
        datasource.delete(id)
    }
}