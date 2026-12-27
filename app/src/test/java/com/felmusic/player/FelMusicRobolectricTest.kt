package com.felmusic.player

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.felmusic.player.core.di.AppContainer
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.designsystem.theme.FelMusicTheme
import com.felmusic.player.domain.model.DataOrigin
import com.felmusic.player.domain.model.Track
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
// SDK 35: Robolectric's SDK 36 sandbox needs Java 21; build machine has JDK 17.
@Config(sdk = [35])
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
    fun `prototype catalog stays isolated from real library`() {
        val container = AppContainer()
        val albums = container.catalogRepository.getAllPrototypeAlbums()
        assertTrue(albums.isNotEmpty())
        assertTrue(albums.all { it.origin == DataOrigin.VISUAL_PROTOTYPE })
        // Real library starts empty until the user picks a folder.
        assertTrue(container.musicRepository.state.value.tracks.isEmpty())
    }

    @Test
    fun `quality badge only claims measured values`() {
        val flac = Track(
            id = "content://test/1",
            title = "Lagu",
            artist = "Artis",
            album = "Album",
            durationMs = 1000L,
            formatLabel = "FLAC",
            sampleRateHz = 96000,
            bitDepth = 24
        )
        assertEquals("FLAC · 24-bit · 96 kHz", flac.qualityLabel)
        val unknown = flac.copy(sampleRateHz = null, bitDepth = null, bitrateKbps = null)
        assertEquals("FLAC", unknown.qualityLabel)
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
    fun `home shows empty state asking for a music folder`() {
        val container = AppContainer()
        composeRule.setContent {
            FelMusicTheme(darkTheme = false) {
                FelMusicRoot(appContainer = container, showSplashOnLaunch = false)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeRule.onNodeWithText("Pilih folder musikmu").assertIsDisplayed()
        composeRule.onNodeWithText("Pilih Folder Musik").assertIsDisplayed()
    }

    @Test
    fun `bottom navigation switches destinations and theme toggle works`() {
        val container = AppContainer()
        composeRule.setContent {
            FelMusicTheme(darkTheme = false) {
                FelMusicRoot(appContainer = container, showSplashOnLaunch = false)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_playlists").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("playlists_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, container.themeMode.value)

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
    }
}
