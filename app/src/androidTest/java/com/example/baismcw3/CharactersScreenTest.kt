package com.example.baismcw3

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharactersScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun invalidIdShowsValidationMessage() {
        compose.onNodeWithText("ID postaci").performTextReplacement("0")
        compose.onNodeWithText("Pobierz postać po ID").performClick()
        compose.onNodeWithText("Wpisz poprawne ID", substring = true).assertIsDisplayed()
    }

    @Test
    fun fetchCharacterByIdShowsResultOrNetworkError() {
        compose.onNodeWithText("Pobierz postać po ID").performClick()
        compose.waitUntil(30_000) {
            compose.onAllNodesWithText("#1 · Rick Sanchez").fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithText("Nie udało", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Nie udało", substring = true).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Nie udało", substring = true).assertIsDisplayed()
            compose.onNodeWithText("Pobierz postać po ID").assertIsEnabled()
            return
        }
        compose.onNodeWithText("#1 · Rick Sanchez").assertIsDisplayed()
    }

    @Test
    fun fetchAllCharactersShowsListOrNetworkError() {
        compose.onNodeWithText("Pobierz wszystkie postaci").performClick()
        compose.waitUntil(120_000) {
            compose.onAllNodesWithText("Postaci:", substring = true).fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithText("Nie udało", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText("Nie udało", substring = true).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Nie udało", substring = true).assertIsDisplayed()
            compose.onNodeWithText("Pobierz postać po ID").assertIsEnabled()
            return
        }
        compose.onNodeWithText("#1 · Rick Sanchez").assertIsDisplayed()
        compose.onNodeWithText("Postaci: 0").assertDoesNotExist()
    }
}
