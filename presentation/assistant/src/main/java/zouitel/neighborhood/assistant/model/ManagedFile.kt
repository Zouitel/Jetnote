package zouitel.neighborhood.assistant.model

import kotlinx.serialization.Serializable

@Serializable
data class ManagedFile(
    val id: Long = 0,
    val folder: String,
    val relativePath: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdAt: Long,
    val updatedAt: Long
)
