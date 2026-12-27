package com.felmusic.player

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.felmusic.player.core.di.AppContainer
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.designsystem.theme.FelMusicTheme
import com.felmusic.player.domain.model.DataOrigin
import com.felmusic.player.presentation.FelMusicRoot
import com.felmusic.player.presentation.feature.splash.FelMusicSplashOverlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FelMusicRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `application identity and branding strings match FelMusic spec`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("FelMusic", context.getString(R.string.app_name))
        assertEquals("Feel Every Note.", context.getString(R.string.app_tagline))
        assertTrue(context is FelMusicApp)
    }

    @Test
    fun `prototype catalog stays clearly marked as visual prototype`() {
        val container = AppContainer()
        val albums = container.catalogRepository.getAllPrototypeAlbums()
        assertTrue(albums.isNotEmpty())
        assertTrue(albums.all { it.origin == DataOrigin.VISUAL_PROTOTYPE })
    }

    @Test
    fun `splash screen renders FelMusic logo and tagline`() {
        var finished = false
        composeRule.setContent {
            FelMusicTheme(darkTheme = false) {
                FelMusicSplashOverlay(
                    onFinished = { finished = true },
                    displayDurationMs = 50L
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeRule.onNodeWithText("FelMusic").assertIsDisplayed()
        composeRule.onNodeWithText("Feel Every Note.").assertIsDisplayed()
    }

    @Test
    fun `home screen renders hero and all four sections`() {
        val container = AppContainer()
        composeRule.setContent {
            FelMusicTheme(darkTheme = false) {
                FelMusicRoot(appContainer = container, showSplashOnLaunch = false)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_featured_card").assertIsDisplayed()
        composeRule.onAllNodesWithText("Glass Resonance").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasText("Recently Played"))
        composeRule.onNodeWithText("Recently Played").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasText("Recently Added"))
        composeRule.onNodeWithText("Recently Added").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasText("Your Albums"))
        composeRule.onNodeWithText("Your Albums").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list")
            .performScrollToNode(hasText("Favorite Music"))
        composeRule.onNodeWithText("Favorite Music").assertIsDisplayed()
    }

    @Test
    fun `bottom navigation switches destinations and preserves home search state`() {
        val container = AppContainer()
        composeRule.setContent {
            FelMusicTheme(darkTheme = false) {
                FelMusicRoot(appContainer = container, showSplashOnLaunch = false)
            }
        }
        composeRule.waitForIdle()

        // Expand search and enter query on Home
        composeRule.onNodeWithTag("home_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_search_input").performTextInput("Aurora")
        composeRule.waitForIdle()

        // Switch to Library
        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_screen").assertIsDisplayed()

        // Switch to Playlists
        composeRule.onNodeWithTag("nav_playlists").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("playlists_screen").assertIsDisplayed()

        // Switch to Settings and toggle Dark theme
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, container.themeMode.value)

        // Return to Home and verify search query was preserved
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeRule.onNodeWithText("Matching Preview Albums").assertIsDisplayed()
    }
}
