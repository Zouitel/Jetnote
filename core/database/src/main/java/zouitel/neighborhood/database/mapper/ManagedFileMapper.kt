package zouitel.neighborhood.database.mapper

import zouitel.neighborhood.database.model.ManagedFile
import zouitel.neighborhood.repository.model.ManagedFile as OutManagedFile

class ManagedFileMapper {
    fun toRepo(file: ManagedFile): OutManagedFile {
        return OutManagedFile(
            id = file.id,
            folder = file.folder,
            relativePath = file.relativePath,
            displayName = file.displayName,
            mimeType = file.mimeType,
            sizeBytes = file.sizeBytes,
            createdAt = file.createdAt,
            updatedAt = file.updatedAt
        )
    }

    fun fromRepo(file: OutManagedFile): ManagedFile {
        return ManagedFile(
            id = file.id,
            folder = file.folder,
            relativePath = file.relativePath,
            displayName = file.displayName,
            mimeType = file.mimeType,
            sizeBytes = file.sizeBytes,
            createdAt = file.createdAt,
            updatedAt = file.updatedAt
        )
    }
}