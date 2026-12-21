package zouitel.neighborhood.domain.usecase

import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.domain.model.Mcp
import zouitel.neighborhood.domain.repository.McpRepository

sealed class McpUseCase {
    class ObserveAll(private val repository: McpRepository) {
        operator fun invoke(): Flow<List<Mcp>> = repository.observeAll
    }

    class Observe(private val repository: McpRepository) {
        operator fun invoke(id: String): Flow<Mcp?> = repository.observe(id)
    }

    class Upsert(private val repository: McpRepository) {
        suspend operator fun invoke(mcp: Mcp) = repository.upsert(mcp)
    }

    class Delete(private val repository: McpRepository) {
        suspend operator fun invoke(id: String) = repository.delete(id)
    }
}