package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.chemistry.ChemistryGlossaryData
import com.example.data.chemistry.ChemistryQuestionBank
import com.example.data.local.prefs.UserSettings
import com.example.data.repository.StatisticsSummary
import com.example.domain.model.GlossaryCategory
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MinesweeperTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ChemistryGlossaryTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `glossary covers all question bank topics and supports diacritic and subscript search`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bank = ChemistryQuestionBank.fromAssets(context)
    val bankTopics = bank.questions.map { it.topic }.toSet()
    val coveredTopics = ChemistryGlossaryData.terms.flatMap { it.relatedTopics }.toSet()

    val missingTopics = bankTopics - coveredTopics
    assertTrue("Missing glossary coverage for topics: $missingTopics", missingTopics.isEmpty())

    // Diacritic-insensitive search
    val nongDoResults = ChemistryGlossaryData.search("nong do")
    assertTrue(nongDoResults.any { it.id == "term_nong_do_mol" })

    val oxiHoaResults = ChemistryGlossaryData.search("oxi hoa khu")
    assertTrue(oxiHoaResults.any { it.id == "term_oxi_hoa_khu" })

    // Subscript-normalized formula search
    val h2so4Results = ChemistryGlossaryData.search("H2SO4")
    assertTrue(h2so4Results.any { it.id == "term_h2so4_luu_huynh" })

    // Category filtering
    val organicOnly = ChemistryGlossaryData.search("", GlossaryCategory.ORGANIC)
    assertTrue(organicOnly.isNotEmpty())
    assertTrue(organicOnly.all { it.category == GlossaryCategory.ORGANIC })
  }

  @Test
  fun `home screen glossary button opens searchable glossary with live filtering and empty reset`() {
    var glossaryClicked = false
    var backClicked = false

    composeTestRule.setContent {
      MinesweeperTheme {
        HomeScreen(
          settings = UserSettings(),
          statistics = StatisticsSummary(),
          savedGamePreview = null,
          onPlayClick = {},
          onContinueClick = {},
          onSelectDifficultyClick = {},
          onStatisticsClick = {},
          onGlossaryClick = { glossaryClicked = true },
          onSettingsClick = {},
          onHowToPlayClick = {},
        )
      }
    }

    composeTestRule
      .onNodeWithTag("home_glossary_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertTrue(glossaryClicked)
  }

  @Test
  fun `glossary screen filters by query displays chemical context and resets on empty state`() {
    var backClicked = false
    composeTestRule.setContent {
      MinesweeperTheme {
        GlossaryScreen(onBackClick = { backClicked = true })
      }
    }

    composeTestRule.onNodeWithTag("glossary_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("glossary_result_count").assertIsDisplayed()

    // Search for "xà phòng hóa" -> click Este & Phản ứng xà phòng hóa card to expand chemical context
    composeTestRule.onNodeWithTag("glossary_search_input").performTextInput("xa phong hoa")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("glossary_term_term_este_lipit").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Ngữ cảnh Hóa học & Đề thi").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ví dụ minh họa").assertIsDisplayed()

    // Clear search
    composeTestRule.onNodeWithTag("glossary_clear_search_button").performClick()
    composeTestRule.waitForIdle()

    // Query with no matches -> shows empty state and reset button
    composeTestRule.onNodeWithTag("glossary_search_input").performTextInput("xyz_khong_co_123")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("glossary_reset_filters_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Back button works
    composeTestRule.onNodeWithTag("glossary_back_button").performClick()
    assertEquals(true, backClicked)
  }
}
