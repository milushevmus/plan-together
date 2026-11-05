package com.plantogether.data

import com.plantogether.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Test

class SessionRepositoryTest {
    @Test fun `deletion waits for pending writes and removed sessions cannot be restored by an update`() = runBlocking {
        val dao = MemoryDao()
        val repository = SessionRepository(dao)
        val id = repository.create()
        val candidate = Candidate(Catalogue.photographyWalk, "A shared activity")
        val writeStarted = CompletableDeferred<Unit>()
        val releaseWrite = CompletableDeferred<Unit>()
        dao.beforeWrite = { writeStarted.complete(Unit); releaseWrite.await() }
        val writing = launch {
            repository.update(id) { it.copy(
                first = Profile(name = "Alex"), second = Profile(name = "Sam"),
                firstSelections = setOf(candidate.template.id), secondSelections = setOf(candidate.template.id),
                saved = SavedPlan(candidate, listOf("Alex", "Sam"), setOf("photo-walk:0")), stage = Stage.SAVED
            ) }
        }
        writeStarted.await()
        val deleting = async(start = CoroutineStart.UNDISPATCHED) { repository.deleteAll() }
        assertFalse("Deletion must wait for an in-progress write", deleting.isCompleted)
        releaseWrite.complete(Unit)
        writing.join()
        deleting.await()
        assertTrue(dao.rows.value.isEmpty())
        assertTrue("An obsolete action must not recreate deleted data", runCatching {
            repository.update(id) { it.copy(stage = Stage.EXPLORE) }
        }.isFailure)
        assertTrue(dao.rows.value.isEmpty())
        dao.beforeWrite = {}
        val freshId = repository.create()
        assertNotEquals(id, freshId)
        assertEquals(listOf(freshId), dao.rows.value.map { it.id })
    }

    private class MemoryDao : SessionDao {
        val rows = MutableStateFlow<List<SessionEntity>>(emptyList())
        var beforeWrite: suspend () -> Unit = {}
        override fun observeAll() = rows
        override suspend fun get(id: String) = rows.value.firstOrNull { it.id == id }
        override suspend fun put(entity: SessionEntity) {
            beforeWrite()
            rows.value = rows.value.filterNot { it.id == entity.id } + entity
        }
        override suspend fun deleteAll() { rows.value = emptyList() }
    }
}
