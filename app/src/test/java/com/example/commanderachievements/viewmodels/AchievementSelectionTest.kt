package com.example.commanderachievements.viewmodels

import com.example.commanderachievements.models.Achievement
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementSelectionTest {
    private fun achievement(id: Int) = Achievement(
        id = id.toString(),
        title = "Achievement $id",
        description = "",
        rarity = "",
        category = "",
        points = 0,
        reward = ""
    )

    @Test
    fun refreshExcludesCurrentAchievementsWhenEnoughAlternativesExist() {
        val available = (1..10).map(::achievement)
        var current = available.take(3)
        repeat(100) {
            val next = selectAchievements(available, current, Random(it))
            assertEquals(3, next.size)
            assertEquals(3, next.map { achievement -> achievement.id }.distinct().size)
            assertTrue(next.none { it in current })
            current = next
        }
    }

    @Test
    fun refreshUsesEveryAvailableAlternativeBeforeReusingCurrentAchievements() {
        val available = (1..5).map(::achievement)
        val next = selectAchievements(available, available.take(3), Random(1))

        assertEquals(3, next.size)
        assertTrue(next.containsAll(available.drop(3)))
        assertEquals(1, next.count { it in available.take(3) })
    }

    @Test
    fun handlesSmallEmptyAndDuplicatePools() {
        val available = (1..2).map(::achievement)
        assertEquals(emptyList<Achievement>(), selectAchievements(emptyList(), emptyList()))
        assertEquals(
            available.toSet(),
            selectAchievements(available + available, available, Random(2)).toSet()
        )
        assertEquals(2, selectAchievements(available + available, available, Random(2)).size)
    }
}
