package com.plantogether.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sessions")
data class SessionEntity(@PrimaryKey val id: String, val createdAt: Long, val payload: String)

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY createdAt DESC, id ASC")
    fun observeAll(): Flow<List<SessionEntity>>
    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun get(id: String): SessionEntity?
    @Upsert suspend fun put(entity: SessionEntity)
    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}

@Database(entities = [SessionEntity::class], version = 1, exportSchema = true)
abstract class SessionDatabase : RoomDatabase() { abstract fun sessions(): SessionDao }
