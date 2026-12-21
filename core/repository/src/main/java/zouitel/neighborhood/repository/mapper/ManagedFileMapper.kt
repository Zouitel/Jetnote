package zouitel.neighborhood.repository.mapper

import zouitel.neighborhood.repository.model.ManagedFile
import zouitel.neighborhood.domain.model.ManagedFile as OutManagedFile

class ManagedFileMapper {
    fun toDomain(fils: List<ManagedFile>) = fils.map { toDomain(it) }

    fun toDomain(file: ManagedFile?): OutManagedFile {
        return OutManagedFile(
            id = file?.id ?: 0,
            folder = file?.folder ?: "",
            relativePath = file?.relativePath ?: "",
            displayName = file?.displayName ?: "",
            mimeType = file?.mimeType ?: "",
            sizeBytes = file?.sizeBytes ?: 0,
            createdAt = file?.createdAt ?: 0,
            updatedAt = file?.updatedAt ?: 0
        )
    }

    fun fromDomain(file: OutManagedFile): ManagedFile {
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