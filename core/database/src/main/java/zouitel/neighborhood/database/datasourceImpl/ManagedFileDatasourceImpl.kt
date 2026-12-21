package zouitel.neighborhood.database.datasourceImpl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import zouitel.neighborhood.database.dao.ManagedFileDAO
import zouitel.neighborhood.database.mapper.ManagedFileMapper
import zouitel.neighborhood.repository.datasource.ManagedFileDatasource
import zouitel.neighborhood.repository.model.ManagedFile

class ManagedFileDatasourceImpl(
    private val dao: ManagedFileDAO,
    private val mapper: ManagedFileMapper
): ManagedFileDatasource {
    override suspend fun upsert(file: ManagedFile) {
        dao.upsert(mapper.fromRepo(file))
    }

    override suspend fun observe(id: Long): Flow<ManagedFile?> {
        return dao.observe(id).map { it?.let { mapper.toRepo(it) } }
    }

    override suspend fun getByPath(relativePath: String): ManagedFile? {
        return dao.getByPath(relativePath)?.let { mapper.toRepo(it) }
    }

    override fun observeByFolder(folder: String): Flow<List<ManagedFile>> {
        return dao.observeByFolder(folder).map { list -> list.map { mapper.toRepo(it) } }
    }

    override suspend fun deleteById(id: Long): Int {
        return dao.deleteById(id)
    }

    override suspend fun deleteByPath(relativePath: String): Int {
        return dao.deleteByPath(relativePath)
    }

    override suspend fun deleteByFolder(folder: String): Int {
        return dao.deleteByFolder(folder)
    }
}
