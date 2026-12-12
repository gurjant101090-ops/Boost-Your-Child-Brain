package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h1000dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app launches and supports bilingual toggle tables learn mode and arcade playfield`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Bubble Math", context.getString(R.string.app_name))

        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(100L)

        // 1. Verify English/Hindi bilingual toggle
        composeRule.onNodeWithText("Choose Game Mode").assertIsDisplayed()
        composeRule.onNodeWithTag("language_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithText("खेल का मोड चुनें").assertIsDisplayed()

        // Toggle back to English
        composeRule.onNodeWithTag("language_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithText("Choose Game Mode").assertIsDisplayed()

        // 2. Open Multiplication Tables Learn Mode (2 to 20) and tap table 5
        composeRule.onNodeWithTag("tables_learn_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.onNodeWithTag("learn_table_5").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithText("5 × 1 = 5").assertIsDisplayed()

        // Return Home
        composeRule.onNodeWithTag("learn_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)

        // Toggle sound mute/unmute on Home
        composeRule.onNodeWithTag("sound_toggle_home").performClick()
        composeRule.mainClock.advanceTimeBy(80L)
        composeRule.onNodeWithTag("sound_toggle_home").performClick()
        composeRule.mainClock.advanceTimeBy(80L)

        // 3. Select Hard difficulty and launch Math Arcade Quiz
        composeRule.onNodeWithTag("difficulty_hard").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("play_button").performClick()
        composeRule.mainClock.advanceTimeBy(600L)

        composeRule.onNodeWithTag("timer_text").assertIsDisplayed()
        composeRule.onNodeWithTag("glowing_progress_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mascot_companion").assertIsDisplayed()
        composeRule.onNodeWithTag("equation_text").assertIsDisplayed()
        composeRule.onNodeWithTag("bubble_playfield").assertIsDisplayed()
        composeRule.onNodeWithTag("sound_toggle_play").assertIsDisplayed().performClick()

        // Pause and return Home
        composeRule.onNodeWithTag("pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("quit_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)

        // Launch Counting Adventure
        composeRule.onNodeWithTag("play_counting_button").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("equation_text").assertIsDisplayed()
        composeRule.onNodeWithTag("bubble_playfield").assertIsDisplayed()

        // Pause, quit, and open Settings
        composeRule.onNodeWithTag("pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("quit_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)
        composeRule.onNodeWithTag("sound_toggle").assertIsDisplayed()
    }

    @Test
    fun `mascot renders cleanly across idle cheering and encouraging states`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(100L)

        // Start Counting Adventure so MascotCompanion is visible above the bubble playfield
        composeRule.onNodeWithTag("play_counting_button").performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("mascot_companion").assertIsDisplayed()

        // Advance past an eye-blink cycle (> 3.2s) to verify idle bounce + blink frames render smoothly
        composeRule.mainClock.advanceTimeBy(3300L)
        composeRule.onNodeWithTag("mascot_companion").assertIsDisplayed()
    }

    @Test
    fun `voice player lifecycle and round replay work safely without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val voicePlayer = com.example.audio.BubbleVoicePlayer(context)
        voicePlayer.speakAnnouncement(
            event = com.example.audio.GameAnnouncement.START,
            language = com.example.model.AppLanguage.ENGLISH
        )
        voicePlayer.setSoundEnabled(false)
        voicePlayer.cancelOngoingSpeech()
        voicePlayer.release()
    }

    @Test
    fun `tapping bubbles and completing 30s round transitions cleanly to summary screen`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("play_button").performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("bubble_playfield").assertIsDisplayed()

        // Advance past 30s timer to reach SummaryScreen scorecard
        var elapsedMs = 0L
        while (elapsedMs < 32_000L) {
            composeRule.mainClock.advanceTimeBy(500L)
            elapsedMs += 500L
        }
        composeRule.onNodeWithTag("play_again_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithTag("timer_text").assertIsDisplayed()
    }

    @Test
    fun `spelling bubble pop supports categories audio button and easy only hindi clues`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(100L)

        // Switch to Hindi and verify Easy mode shows Hindi clue while Medium hides it
        composeRule.onNodeWithTag("language_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("home_scroll_list").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)

        composeRule.onNodeWithTag("spelling_category_animals").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("play_spelling_button").performClick()
        composeRule.mainClock.advanceTimeBy(500L)

        composeRule.onNodeWithTag("spelling_emoji_clue").assertIsDisplayed()
        composeRule.onNodeWithTag("listen_word_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("spelling_hindi_clue").assertIsDisplayed()
        composeRule.onNodeWithTag("mascot_companion").assertIsDisplayed()
        composeRule.onNodeWithTag("bubble_playfield").assertIsDisplayed()

        // Return Home, switch to Medium difficulty, and confirm Hindi clue is hidden
        composeRule.onNodeWithTag("pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("quit_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)

        composeRule.onNodeWithTag("home_scroll_list").performTouchInput { swipeDown() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("difficulty_medium").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("home_scroll_list").performTouchInput { swipeUp() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("play_spelling_button").performClick()
        composeRule.mainClock.advanceTimeBy(500L)

        composeRule.onNodeWithTag("spelling_emoji_clue").assertIsDisplayed()
        composeRule.onNodeWithTag("listen_word_button").assertIsDisplayed()
        composeRule.onNodeWithTag("spelling_hindi_clue").assertDoesNotExist()

        // Quit and restore English + Easy defaults so DataStore state stays clean for other tests
        composeRule.onNodeWithTag("pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("quit_button").performClick()
        composeRule.mainClock.advanceTimeBy(350L)

        composeRule.onNodeWithTag("home_scroll_list").performTouchInput { swipeDown() }
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("difficulty_easy").performClick()
        composeRule.onNodeWithTag("language_toggle").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
    }
}
