package zouitel.neighborhood.domain.repository

import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.domain.model.ManagedFile

interface ManagedFileRepository {
    suspend fun upsert(file: ManagedFile)

    suspend fun observe(id: Long): Flow<ManagedFile?>

    suspend fun getByPath(relativePath: String): ManagedFile?

    fun observeByFolder(folder: String): Flow<List<ManagedFile>>

    suspend fun deleteById(id: Long): Int

    suspend fun deleteByPath(relativePath: String): Int

    suspend fun deleteByFolder(folder: String): Int
}
