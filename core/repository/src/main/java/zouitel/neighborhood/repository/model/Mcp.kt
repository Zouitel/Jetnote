package zouitel.neighborhood.repository.model

import kotlin.uuid.Uuid

data class Mcp(
    val id: String,
    val type: String,
    val commonOptions: String,
    val url: String
)