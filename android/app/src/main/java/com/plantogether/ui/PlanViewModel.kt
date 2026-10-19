package com.plantogether.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plantogether.data.SessionRepository
import com.plantogether.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppState(
    val sessions: List<Session> = emptyList(), val loading: Boolean = true,
    val pendingWrites: Int = 0, val error: String? = null, val unlockedSession: String? = null
) { val busy get() = pendingWrites > 0 }

class PlanViewModel(private val repository: SessionRepository) : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()
    private var observation: Job? = null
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
                _state.update { it.copy(loading = false, error = "Could not read saved sessions. Your stored data has been kept. Try again.") }
            }
        }
    }
    fun clearError() { _state.update { it.copy(error = null) } }
    private fun work(block: suspend () -> Unit) {
        _state.update { it.copy(pendingWrites = it.pendingWrites + 1) }
        viewModelScope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                _state.update { it.copy(error = "Could not save that change. The last saved version is kept. Please try the action again.") }
            } finally { _state.update { it.copy(pendingWrites = it.pendingWrites - 1) } }
        }
    }
    private fun change(id: String, block: (Session) -> Session) = work { repository.update(id, block) }
    fun create(open: (String) -> Unit) = work { open(repository.create()) }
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
            firstSelections = emptySet(), secondSelections = emptySet())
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
        change(id) { require(it.candidates.isNotEmpty()); it.copy(stage = Stage.HANDOVER_FIRST) }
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
        change(id) {
            require(it.saved == null)
            it.copy(stage = target, editing = true, candidates = emptyList(), eligibleCount = 0,
                firstSelections = emptySet(), secondSelections = emptySet())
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
