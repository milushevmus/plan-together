package com.plantogether.domain

data class MatchResult(val candidates: List<Candidate>, val eligibleCount: Int)

object Matching {
    fun prepare(catalogue: List<ActivityTemplate>, settings: Settings, first: Profile, second: Profile): MatchResult {
        val remaining = catalogue.distinctBy { it.id }.filter { a ->
            a.minutes <= settings.minutes && a.costCents <= settings.budgetCents &&
                (settings.setting == Setting.EITHER || a.setting == Setting.EITHER || a.setting == settings.setting) &&
                a.intensity <= first.intensity && a.intensity <= second.intensity &&
                a.categories.intersect(first.exclusions + second.exclusions).isEmpty()
        }.toMutableList()
        val count = remaining.size
        val selected = mutableListOf<ActivityTemplate>()
        while (remaining.isNotEmpty() && selected.size < 3) {
            val usedCategories = selected.map { it.primaryCategory }.toSet()
            val next = remaining.sortedWith(
                compareByDescending<ActivityTemplate> { a ->
                    listOf(first, second).count { it.interests.intersect(a.interests).isNotEmpty() }
                }.thenByDescending { it.primaryCategory !in usedCategories }
                    .thenByDescending { a -> first.interests.intersect(a.interests).size + second.interests.intersect(a.interests).size }
                    .thenBy { it.id }
            ).first()
            selected += next
            remaining.remove(next)
        }
        return MatchResult(selected.map { Candidate(it, relevance(it, first, second)) }, count)
    }

    private fun relevance(a: ActivityTemplate, first: Profile, second: Profile): String =
        listOf(first, second).joinToString("\n") { person ->
            val tags = person.interests.intersect(a.interests).sortedBy { it.ordinal }.map { it.label.lowercase() }
            if (tags.isEmpty()) "${person.name}: no direct interest match; fits your shared limits."
            else "${person.name}: matches ${tags.joinToString(", ")}."
        }
}

fun mutualSelections(first: Set<String>, second: Set<String>): Set<String> = first intersect second
