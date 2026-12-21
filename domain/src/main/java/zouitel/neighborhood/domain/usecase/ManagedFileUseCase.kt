package zouitel.neighborhood.domain.usecase

import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.domain.model.ManagedFile
import zouitel.neighborhood.domain.repository.ManagedFileRepository

sealed class ManagedFileUseCase {
    class Upsert(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(file: ManagedFile) = repository.upsert(file)
    }

    class Observe(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(id: Long): Flow<ManagedFile?> = repository.observe(id)
    }

    class GetByPath(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(relativePath: String): ManagedFile? = repository.getByPath(relativePath)
    }

    class ObserveByFolder(private val repository: ManagedFileRepository) {
        operator fun invoke(folder: String): Flow<List<ManagedFile>> = repository.observeByFolder(folder)
    }

    class DeleteById(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(id: Long): Int = repository.deleteById(id)
    }

    class DeleteByPath(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(relativePath: String): Int = repository.deleteByPath(relativePath)
    }

    class DeleteByFolder(private val repository: ManagedFileRepository) {
        suspend operator fun invoke(folder: String): Int = repository.deleteByFolder(folder)
    }
}