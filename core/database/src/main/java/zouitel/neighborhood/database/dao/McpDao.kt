package zouitel.neighborhood.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import zouitel.neighborhood.database.model.Mcp

@Dao
interface McpDao {
    @get: Query("SELECT * FROM MCP_TABLE")
    val observeAll: Flow<List<Mcp>>

    @Query("SELECT * FROM MCP_TABLE WHERE id = :id")
    fun observe(id: String): Flow<Mcp?>

    @Upsert
    fun upsert(mcp: Mcp)

    @Query("DELETE FROM MCP_TABLE WHERE id = :id")
    suspend fun delete(id: String)
}