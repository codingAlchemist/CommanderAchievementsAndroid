package com.example.commanderachievements.views

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.commanderachievements.models.Achievement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun refreshButtonDisplaysUpdatedAchievements() {
        fun achievement(id: String) = Achievement(id, id, "description", "", "", 0)
        var achievements by mutableStateOf(listOf(achievement("first")))
        composeRule.setContent {
            GameScreen(
                achievements = achievements,
                loadError = null,
                onRefreshClick = { achievements = listOf(achievement("second")) }
            )
        }

        composeRule.onNodeWithText("Achievement first description").assertExists()
        composeRule.onNodeWithContentDescription("Refresh").performClick()
        composeRule.onNodeWithText("Achievement first description").assertDoesNotExist()
        composeRule.onNodeWithText("Achievement second description").assertExists()
    }

    @Test
    fun countersCanBeShownHiddenAndResetIndependently() {
        composeRule.setContent { GameScreen(achievements = emptyList(), loadError = null) }

        composeRule.onNodeWithText("Poison counters: 0").assertDoesNotExist()
        composeRule.onNodeWithText("Experience counters: 0").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show poison counters").assertIsOff().performClick()
        composeRule.onNodeWithText("Show experience counters").assertIsOff().performClick()
        composeRule.onNodeWithText("Close").performClick()

        composeRule.onNodeWithText("Poison counters: 0").assertExists()
        composeRule.onNodeWithText("Experience counters: 0").assertExists()
        composeRule.onNodeWithContentDescription("Remove Poison counters").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Add Poison counters").performClick()
        composeRule.onNodeWithContentDescription("Add Experience counters").performClick()
        composeRule.onNodeWithContentDescription("Add Experience counters").performClick()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show poison counters").assertIsOn().performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithText("Poison counters: 1").assertDoesNotExist()
        composeRule.onNodeWithText("Experience counters: 2").assertExists()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show poison counters").performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithText("Poison counters: 1").assertExists()
        composeRule.onNodeWithContentDescription("Remove Experience counters").performClick()
        composeRule.onNodeWithText("Experience counters: 1").assertExists()

        composeRule.onNodeWithText("New Game").performClick()
        composeRule.onNodeWithText("Poison counters: 0").assertExists()
        composeRule.onNodeWithText("Experience counters: 0").assertExists()
    }

    @Test
    fun settingsAndCountsSurviveStateRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent { GameScreen(achievements = emptyList(), loadError = null) }

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show poison counters").performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithContentDescription("Add Poison counters").performClick()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Poison counters: 1").assertExists()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show poison counters").assertIsOn()
        composeRule.onNodeWithText("Show experience counters").assertIsOff()
    }

    @Test
    fun manaColorsAreIndependentAndResetForNewGame() {
        composeRule.setContent { GameScreen(achievements = emptyList(), loadError = null) }
        val colors = listOf("Red", "Blue", "Green", "White", "Black", "Colorless")

        colors.forEach { color ->
            composeRule.onNodeWithContentDescription("Remove $color mana")
                .performScrollTo()
                .assertIsNotEnabled()
            composeRule.onNodeWithContentDescription("Add $color mana")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText("$color mana: 1").assertExists()
        }
        composeRule.onNodeWithContentDescription("Add Red mana").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Remove Blue mana").performScrollTo().performClick()
        composeRule.onNodeWithText("Red mana: 2").assertExists()
        composeRule.onNodeWithText("Blue mana: 0").assertExists()
        composeRule.onNodeWithText("Green mana: 1").assertExists()

        composeRule.onNodeWithText("New Game").performClick()
        colors.forEach { color -> composeRule.onNodeWithText("$color mana: 0").assertExists() }
    }

    @Test
    fun manaValuesSurviveStateRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent { GameScreen(achievements = emptyList(), loadError = null) }

        composeRule.onNodeWithContentDescription("Add Red mana").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Add Colorless mana").performScrollTo().performClick()
        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Red mana: 1").assertExists()
        composeRule.onNodeWithText("Colorless mana: 1").assertExists()
        composeRule.onNodeWithText("Blue mana: 0").assertExists()
    }

    @Test
    fun manaTrackerVisibilityRetainsCountsAndSurvivesRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent { GameScreen(achievements = emptyList(), loadError = null) }

        composeRule.onNodeWithContentDescription("Add Red mana").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show mana tracker").assertIsOn().performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithText("Red mana: 1").assertDoesNotExist()

        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithText("Red mana: 1").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Show mana tracker").assertIsOff().performClick()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithText("Red mana: 1").assertExists()
    }
}
