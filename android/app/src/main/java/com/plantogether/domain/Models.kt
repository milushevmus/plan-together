package com.plantogether.domain

import java.math.BigDecimal
import kotlinx.serialization.Serializable

@Serializable enum class Setting(val label: String) { INDOORS("Indoors"), OUTDOORS("Outdoors"), EITHER("Either") }
@Serializable enum class Intensity(val label: String) { GENTLE("Gentle"), LIGHT("Light"), MODERATE("Moderate") }
@Serializable enum class Interest(val label: String) {
    PHOTOGRAPHY("Photography"), CREATIVITY("Creativity"), OUTDOORS("Outdoors"),
    GAMES("Games"), FOOD("Food"), MUSIC("Music"), CONVERSATION("Conversation"), MOVEMENT("Movement")
}
@Serializable enum class Category(val label: String) {
    WALKING("Walking"), ART("Art & making"), GAMES("Games"), FOOD("Food & drink"),
    MUSIC("Music"), EXERCISE("Exercise"), CONVERSATION("Conversation")
}
@Serializable data class SetupDraft(
    val minutes: String = "60", val budget: String = "0", val setting: Setting = Setting.EITHER
) {
    fun validated(): Settings? {
        val time = minutes.trim().toIntOrNull()?.takeIf { it > 0 } ?: return null
        val cents = budgetCents(budget) ?: return null
        return Settings(time, cents, setting)
    }
}

fun budgetCents(input: String): Long? {
    val normalized = input.trim().replace(',', '.')
    if (!Regex("[0-9]+(?:\\.[0-9]{1,2})?").matches(normalized)) return null
    return runCatching { BigDecimal(normalized).movePointRight(2).longValueExact() }.getOrNull()
}
fun euros(cents: Long): String = "EUR ${BigDecimal.valueOf(cents, 2).toPlainString()}"

@Serializable data class Settings(val minutes: Int, val budgetCents: Long, val setting: Setting) {
    init { require(minutes > 0 && budgetCents >= 0) }
}
@Serializable data class Profile(
    val name: String = "", val interests: Set<Interest> = emptySet(),
    val intensity: Intensity = Intensity.LIGHT, val exclusions: Set<Category> = emptySet(),
    val ready: Boolean = false
)
@Serializable data class ActivityTemplate(
    val id: String, val title: String, val description: String,
    val minutes: Int, val costCents: Long, val setting: Setting, val intensity: Intensity,
    val interests: Set<Interest>, val categories: Set<Category>, val primaryCategory: Category,
    val steps: List<String>, val currency: String = "EUR"
) {
    init {
        require(minutes > 0 && costCents >= 0 && currency == "EUR")
        require(id.isNotBlank() && steps.isNotEmpty() && primaryCategory in categories)
    }
}
@Serializable data class Candidate(
    val template: ActivityTemplate, val relevance: String, val source: String = "Curated plan",
    val personalisation: String? = null
)
@Serializable enum class Stage {
    SETUP, PROFILE_FIRST, HANDOVER_PREFERENCES, PROFILE_SECOND, EXPLORE,
    HANDOVER_FIRST, CHOOSE_FIRST, HANDOVER_SECOND, CHOOSE_SECOND, REVEAL, SAVED;

    fun gated(): Stage = when (this) {
        CHOOSE_FIRST -> HANDOVER_FIRST
        CHOOSE_SECOND -> HANDOVER_SECOND
        else -> this
    }
}
@Serializable data class SavedPlan(
    val candidate: Candidate, val participants: List<String>,
    val checkedStepIds: Set<String> = emptySet(), val completed: Boolean = false
) {
    fun stepId(index: Int) = "${candidate.template.id}:$index"
}
@Serializable data class Session(
    val id: String, val createdAt: Long, val formatVersion: Int = 1,
    val draft: SetupDraft = SetupDraft(),
    val first: Profile = Profile(), val second: Profile = Profile(),
    val stage: Stage = Stage.SETUP, val editing: Boolean = false,
    val candidates: List<Candidate> = emptyList(), val eligibleCount: Int = 0,
    val firstSelections: Set<String> = emptySet(), val secondSelections: Set<String> = emptySet(),
    val saved: SavedPlan? = null,
    val roundToken: String? = null, val personalisationNotice: String? = null
) {
    fun profile(person: Int) = if (person == 0) first else second
    fun choices(person: Int) = if (person == 0) firstSelections else secondSelections
    fun profilesValid() = first.ready && second.ready && first.name.isNotBlank() &&
        second.name.isNotBlank() && !first.name.trim().equals(second.name.trim(), ignoreCase = true)
}
