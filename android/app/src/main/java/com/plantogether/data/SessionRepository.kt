package com.plantogether.data

import com.plantogether.domain.*
import java.util.UUID
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/** One atomically replaced aggregate per session; candidates and saved content are snapshots. */
class SessionRepository(private val dao: SessionDao) {
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private fun decode(row: SessionEntity): Session = json.decodeFromString<Session>(row.payload)
        .also { require(it.formatVersion == 1) { "Unsupported session format" } }
    val sessions = dao.observeAll().map { rows -> rows.map(::decode) }

    suspend fun create(): String = mutex.withLock {
        val session = Session(UUID.randomUUID().toString(), System.currentTimeMillis())
        store(session)
        session.id
    }
    suspend fun update(id: String, change: (Session) -> Session) = mutex.withLock {
        val current = decode(requireNotNull(dao.get(id)) { "Session not found" })
        store(change(current))
    }
    suspend fun deleteAll() = mutex.withLock { dao.deleteAll() }
    private suspend fun store(session: Session) {
        dao.put(SessionEntity(session.id, session.createdAt, json.encodeToString(session)))
    }
}
