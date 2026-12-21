package zouitel.neighborhood.repository.repositoryImpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import zouitel.neighborhood.domain.repository.ManagedFileRepository
import zouitel.neighborhood.repository.datasource.ManagedFileDatasource
import zouitel.neighborhood.repository.mapper.ManagedFileMapper
import zouitel.neighborhood.domain.model.ManagedFile as OutManagedFile

class ManagedManagedFileRepositoryImpl(
    private val datasource: ManagedFileDatasource,
    private val mapper: ManagedFileMapper
): ManagedFileRepository {
    override suspend fun upsert(file: OutManagedFile) {
        datasource.upsert(mapper.fromDomain(file))
    }

    override suspend fun observe(id: Long): Flow<OutManagedFile?> {
        return datasource.observe(id).map { mapper.toDomain(it) }
    }

    override suspend fun getByPath(relativePath: String): OutManagedFile? {
        return datasource.getByPath(relativePath)?.let { mapper.toDomain(it) }
    }

    override fun observeByFolder(folder: String): Flow<List<OutManagedFile>> {
        return datasource.observeByFolder(folder).map { mapper.toDomain(it) }
    }

    override suspend fun deleteById(id: Long): Int {
        return datasource.deleteById(id)
    }

    override suspend fun deleteByPath(relativePath: String): Int {
        return datasource.deleteByPath(relativePath)
    }

    override suspend fun deleteByFolder(folder: String): Int {
        return datasource.deleteByFolder(folder)
    }
}
