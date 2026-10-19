package com.plantogether.domain

import org.junit.Assert.*
import org.junit.Test

class MatchingTest {
    private val base = Catalogue.photographyWalk
    private val first = Profile("Alex", setOf(Interest.PHOTOGRAPHY), Intensity.LIGHT, ready = true)
    private val second = Profile("Sam", setOf(Interest.OUTDOORS), Intensity.LIGHT, ready = true)
    private val settings = Settings(45, 500, Setting.OUTDOORS)

    @Test fun `all hard limits are inclusive and cannot be overridden by matching interests`() {
        val exact = base.copy(costCents = 500)
        assertEquals(listOf(exact.id), Matching.prepare(listOf(exact), settings, first, second).candidates.map { it.template.id })
        val violations = listOf(
            "duration" to exact.copy(minutes = 46),
            "budget" to exact.copy(costCents = 501),
            "setting" to exact.copy(setting = Setting.INDOORS),
            "intensity" to exact.copy(intensity = Intensity.MODERATE)
        )
        violations.forEach { (name, activity) ->
            assertTrue(name, Matching.prepare(listOf(activity), settings, first, second).candidates.isEmpty())
        }
        listOf(0, 1).forEach { person ->
            val excluded = first.copy(exclusions = setOf(Category.WALKING))
            assertTrue("person $person exclusion", Matching.prepare(listOf(exact), settings,
                if (person == 0) excluded else first, if (person == 1) excluded else second).candidates.isEmpty())
            val gentle = first.copy(intensity = Intensity.GENTLE)
            assertTrue("person $person intensity", Matching.prepare(listOf(exact), settings,
                if (person == 0) gentle else first, if (person == 1) gentle else second).candidates.isEmpty())
        }
        assertEquals(1, Matching.prepare(listOf(exact.copy(setting = Setting.EITHER)), settings, first, second).eligibleCount)
        assertEquals(1, Matching.prepare(listOf(exact), settings.copy(setting = Setting.EITHER), first, second).eligibleCount)
    }

    @Test fun `zero one and two eligible templates are returned honestly and duplicate IDs never fill a round`() {
        val other = base.copy(id = "second")
        listOf(emptyList(), listOf(base, base), listOf(base, other, other)).forEachIndexed { expected, input ->
            val result = Matching.prepare(input, settings, first, second)
            assertEquals(expected, result.eligibleCount)
            assertEquals(expected, result.candidates.size)
            assertEquals(expected, result.candidates.map { it.template.id }.distinct().size)
        }
    }

    @Test fun `deterministic ranking prefers both people then category variety and stable IDs`() {
        val a = base.copy(id = "a")
        val b = base.copy(id = "b")
        val c = base.copy(id = "c", primaryCategory = Category.ART, categories = setOf(Category.ART))
        val onePerson = base.copy(id = "0-one", interests = setOf(Interest.PHOTOGRAPHY))
        val result = Matching.prepare(listOf(b, onePerson, c, a, a), settings, first, second)
        assertEquals(4, result.eligibleCount)
        assertEquals(listOf("a", "c", "b"), result.candidates.map { it.template.id })
        assertEquals(result, Matching.prepare(listOf(a, c, onePerson, b), settings, first, second))
    }

    @Test fun `interest count breaks a tie and explanations never invent an interest match`() {
        val broad = base.copy(id = "z", interests = base.interests + Interest.CREATIVITY)
        val creative = first.copy(interests = first.interests + Interest.CREATIVITY)
        val result = Matching.prepare(listOf(base, broad), settings, creative, second)
        assertEquals("z", result.candidates.first().template.id)
        val noInterest = Matching.prepare(listOf(base), settings, first.copy(interests = emptySet()), second)
        assertTrue(noInterest.candidates.single().relevance.contains("Alex: no direct interest match"))
        assertTrue(noInterest.candidates.single().relevance.contains("Sam: matches outdoors"))
    }

    @Test fun `money input preserves cents and rejects invalid or overflowing budgets`() {
        assertEquals(0L, budgetCents("0"))
        assertEquals(501L, budgetCents("5,01"))
        assertEquals(500L, budgetCents("5.00"))
        listOf("-1", "1.001", "NaN", "", "999999999999999999999999999").forEach { assertNull(it, budgetCents(it)) }
        assertEquals(1, Matching.prepare(listOf(base.copy(costCents = 501)),
            settings.copy(budgetCents = requireNotNull(budgetCents("5.01"))), first, second).eligibleCount)
    }
}
