package com.plantogether.domain

import org.junit.Assert.*
import org.junit.Test

class MutualSelectionsTest {
    @Test fun `only the exact intersection is revealed including multiple mutual favourites`() {
        assertEquals(setOf("walk", "sketch"),
            mutualSelections(setOf("walk", "sketch", "music"), setOf("game", "sketch", "walk")))
    }
    @Test fun `empty selections and disjoint choices produce no mutual favourites`() {
        listOf(emptySet<String>() to emptySet(), emptySet<String>() to setOf("walk"),
            setOf("walk") to emptySet(), setOf("walk") to setOf("game")).forEach { (first, second) ->
            assertTrue(mutualSelections(first, second).isEmpty())
        }
    }
}
