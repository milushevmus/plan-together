package com.plantogether.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plantogether.data.SessionRepository
import com.plantogether.data.PersonalisationClient
import com.plantogether.domain.*
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppState(
    val sessions: List<Session> = emptyList(), val loading: Boolean = true,
    val pendingWrites: Int = 0, val error: String? = null, val unlockedSession: String? = null,
    val personalising: Set<String> = emptySet()
) { val busy get() = pendingWrites > 0 }

class PlanViewModel(private val repository: SessionRepository, private val personalisation: PersonalisationClient) : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()
    private var observation: Job? = null
    private val personalisationJobs = mutableMapOf<String, Job>()
    init { observe() }

    fun observe() {
        observation?.cancel()
        observation = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                repository.sessions.collect { sessions ->
                    _state.update { it.copy(sessions = sessions, loading = false) }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                _state.update { it.copy(loading = false, error = "Your saved plans couldn't be opened. They're still on this phone. Please try again.") }
            }
        }
    }
    fun clearError() { _state.update { it.copy(error = null) } }
    private fun work(
        errorMessage: String = "That change couldn't be saved. Your last saved version is still here. Please try again.",
        block: suspend () -> Unit
    ) {
        _state.update { it.copy(pendingWrites = it.pendingWrites + 1) }
        viewModelScope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                _state.update { it.copy(error = errorMessage) }
            } finally { _state.update { it.copy(pendingWrites = it.pendingWrites - 1) } }
        }
    }
    private fun change(id: String, block: (Session) -> Session) = work {
        var newRound: Session? = null
        repository.update(id) { old ->
            block(old).also { next ->
                if (next.roundToken != null && next.roundToken != old.roundToken &&
                    next.stage == Stage.EXPLORE && next.candidates.isNotEmpty()) newRound = next
            }
        }
        newRound?.let(::personalise)
    }
    private fun cancelPersonalisation(id: String): Boolean {
        val job = personalisationJobs.remove(id)
        job?.cancel()
        _state.update { it.copy(personalising = it.personalising - id) }
        return job != null
    }
    private fun personalise(snapshot: Session) {
        cancelPersonalisation(snapshot.id)
        _state.update { it.copy(personalising = it.personalising + snapshot.id) }
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                // The HTTP operation is outside the repository's mutex/transform.
                val result = personalisation.personalise(snapshot)
                repository.update(snapshot.id) { current ->
                    if (current.roundToken == snapshot.roundToken && current.stage == Stage.EXPLORE &&
                        current.saved == null && current.firstSelections.isEmpty() && current.secondSelections.isEmpty() &&
                        current.draft == snapshot.draft && current.first == snapshot.first && current.second == snapshot.second &&
                        current.candidates == snapshot.candidates) {
                        current.copy(candidates = result.candidates, personalisationNotice = result.notice, roundToken = null)
                    } else current // A late response cannot replace a newer/frozen round.
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                _state.update { it.copy(error = "We couldn't save that personal touch. Your ready-made plans are still here.") }
            } finally {
                if (personalisationJobs[snapshot.id] == coroutineContext[Job]) {
                    personalisationJobs.remove(snapshot.id)
                    _state.update { it.copy(personalising = it.personalising - snapshot.id) }
                }
            }
        }
        personalisationJobs[snapshot.id] = job
        job.start()
    }
    fun create(open: (String) -> Unit) = work { open(repository.create()) }
    fun deleteLocalData(onDeleted: () -> Unit) = work("Could not delete local data. Please try again.") {
        lockChoices()
        val jobs = personalisationJobs.values.toList()
        personalisationJobs.clear()
        _state.update { it.copy(personalising = emptySet()) }
        jobs.forEach { it.cancel() }
        // Finish cancelled jobs before deleting, including a result already being saved.
        jobs.joinAll()
        repository.deleteAll()
        _state.update { it.copy(sessions = emptyList(), error = null) }
        observe()
        onDeleted()
    }
    fun draft(id: String, draft: SetupDraft) = change(id) { it.copy(draft = draft) }
    fun profile(id: String, person: Int, profile: Profile) = change(id) {
        if (person == 0) it.copy(first = profile) else it.copy(second = profile)
    }
    private fun prepared(session: Session): Session {
        val settings = requireNotNull(session.draft.validated())
        require(session.profilesValid())
        val result = Matching.prepare(Catalogue.all, settings, session.first, session.second)
        return session.copy(stage = Stage.EXPLORE, editing = false,
            candidates = result.candidates, eligibleCount = result.eligibleCount,
            firstSelections = emptySet(), secondSelections = emptySet(),
            roundToken = UUID.randomUUID().toString(),
            personalisationNotice = if (result.candidates.isEmpty()) null else "Your plans are ready to explore together.")
    }
    fun continueSetup(id: String) = change(id) {
        requireNotNull(it.draft.validated())
        if (it.editing && it.profilesValid()) prepared(it) else it.copy(stage = Stage.PROFILE_FIRST)
    }
    fun finishProfile(id: String, person: Int) = change(id) { old ->
        val p = old.profile(person)
        require(p.name.isNotBlank())
        require(!p.name.trim().equals(old.profile(1 - person).name.trim(), true))
        val saved = p.copy(name = p.name.trim(), ready = true)
        val updated = if (person == 0) old.copy(first = saved) else old.copy(second = saved)
        when {
            updated.editing && updated.profilesValid() -> prepared(updated)
            person == 0 -> updated.copy(stage = Stage.HANDOVER_PREFERENCES)
            else -> prepared(updated)
        }
    }
    fun stage(id: String, stage: Stage) = change(id) { it.copy(stage = stage) }
    fun startChoices(id: String) {
        lockChoices()
        val interrupted = cancelPersonalisation(id)
        change(id) {
            require(it.candidates.isNotEmpty())
            it.copy(stage = Stage.HANDOVER_FIRST, roundToken = null,
                personalisationNotice = if (interrupted) "You've kept these ready-made plans for this round." else it.personalisationNotice)
        }
    }
    fun unlock(id: String, person: Int) {
        _state.update { it.copy(unlockedSession = id) }
        stage(id, if (person == 0) Stage.CHOOSE_FIRST else Stage.CHOOSE_SECOND)
    }
    fun lockChoices() { _state.update { it.copy(unlockedSession = null) } }
    fun toggleChoice(id: String, person: Int, candidateId: String) = change(id) {
        require(it.stage == if (person == 0) Stage.CHOOSE_FIRST else Stage.CHOOSE_SECOND)
        require(candidateId in it.candidates.map { c -> c.template.id })
        val selected = it.choices(person).let { choices -> if (candidateId in choices) choices - candidateId else choices + candidateId }
        if (person == 0) it.copy(firstSelections = selected) else it.copy(secondSelections = selected)
    }
    fun finishChoices(id: String, person: Int) {
        lockChoices()
        change(id) {
            require(it.stage == if (person == 0) Stage.CHOOSE_FIRST else Stage.CHOOSE_SECOND)
            it.copy(stage = if (person == 0) Stage.HANDOVER_SECOND else Stage.REVEAL)
        }
    }
    fun chooseAgain(id: String) {
        lockChoices()
        change(id) { it.copy(stage = Stage.HANDOVER_FIRST, firstSelections = emptySet(), secondSelections = emptySet()) }
    }
    fun edit(id: String, target: Stage) {
        lockChoices()
        cancelPersonalisation(id)
        change(id) {
            require(it.saved == null)
            it.copy(stage = target, editing = true, candidates = emptyList(), eligibleCount = 0,
                firstSelections = emptySet(), secondSelections = emptySet(), roundToken = null, personalisationNotice = null)
        }
    }
    fun save(id: String, templateId: String) = change(id) {
        require(templateId in mutualSelections(it.firstSelections, it.secondSelections))
        val candidate = it.candidates.first { c -> c.template.id == templateId }
        it.copy(stage = Stage.SAVED, saved = SavedPlan(candidate, listOf(it.first.name, it.second.name)))
    }
    fun checkStep(id: String, index: Int) = change(id) {
        val saved = requireNotNull(it.saved)
        require(index in saved.candidate.template.steps.indices)
        val step = saved.stepId(index)
        val checks = if (step in saved.checkedStepIds) saved.checkedStepIds - step else saved.checkedStepIds + step
        it.copy(saved = saved.copy(checkedStepIds = checks, completed = saved.completed && checks.size == saved.candidate.template.steps.size))
    }
    fun complete(id: String) = change(id) {
        val saved = requireNotNull(it.saved)
        it.copy(saved = saved.copy(completed = true,
            checkedStepIds = saved.candidate.template.steps.indices.map(saved::stepId).toSet()))
    }
}
