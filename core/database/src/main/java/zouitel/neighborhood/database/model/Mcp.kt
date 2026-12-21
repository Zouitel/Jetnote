package zouitel.neighborhood.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mcp_table")
data class Mcp(
    @PrimaryKey @ColumnInfo(name = "id", defaultValue = "1")
    val id: String,
    @ColumnInfo(name = "type", defaultValue = "")
    val type: String,
    @ColumnInfo(name = "commonOptions", defaultValue = "")
    val commonOptions: String,
    @ColumnInfo(name = "url", defaultValue = "")
    val url: String
)