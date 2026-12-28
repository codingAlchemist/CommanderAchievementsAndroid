package com.example.commanderachievements.views

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GameCreationViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun startGameEnabledWhenRosterIsComplete() {
        var startedPlayers: List<String> = emptyList()

        composeRule.setContent {
            GameCreationView(
                showBackButton = false,
                onStartGame = { players -> startedPlayers = players }
            )
        }

        composeRule.onNodeWithText("Start Game").assertIsNotEnabled()

        listOf("Alyssa", "Derek", "Nadia", "Marcus").forEach { playerName ->
            composeRule.onNodeWithText("Player Name").performTextInput(playerName)
            composeRule.onNodeWithText("Add Player").performClick()
        }

        composeRule.onNodeWithText("Start Game").assertIsEnabled().performClick()
        assertEquals(listOf("Alyssa", "Derek", "Nadia", "Marcus"), startedPlayers)
    }

    @Test
    fun removePlayerUpdatesRosterCount() {
        composeRule.setContent {
            GameCreationView(showBackButton = false)
        }

        listOf("Alyssa", "Derek").forEach { playerName ->
            composeRule.onNodeWithText("Player Name").performTextInput(playerName)
            composeRule.onNodeWithText("Add Player").performClick()
        }

        composeRule.onNodeWithText("Players (2/4)").assertExists()
        composeRule.onNodeWithContentDescription("Remove Alyssa").performClick()
        composeRule.onNodeWithText("Players (1/4)").assertExists()
    }
}
