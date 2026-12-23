package io.github.jrayala_livecode.p2plibrary.ui.player

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.playback.PlayerState
import io.github.jrayala_livecode.p2plibrary.playback.QueueEntry
import io.github.jrayala_livecode.p2plibrary.playback.Resolving
import io.github.jrayala_livecode.p2plibrary.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val one = TrackItem("r1", "First song", "The Band", availability = "owned", durationSec = 100)
private val two = TrackItem("r2", "Second song", "The Band")

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class NowPlayingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val player = FakePlayer(
        PlayerState(
            track = one, playing = true, durationMs = 100_000,
            queue = listOf(QueueEntry(0, one), QueueEntry(1, two)),
        ),
    )

    private var stopped = 0

    private fun show(resolving: Resolving? = null, canStop: Boolean = true) = compose.setContent {
        AppTheme {
            val state by player.state.collectAsState()
            NowPlayingScreen(state, resolving, player, onBack = {}, onStop = { stopped++; Unit }.takeIf { canStop })
        }
    }

    @Test
    fun controlsDriveThePlayer() {
        show()
        listOf("Pause", "Next song", "Previous song", "Shuffle off", "Repeat off").forEach {
            compose.onNodeWithContentDescription(it).performClick()
        }
        compose.onNodeWithText("Second song").performClick()
        compose.onNodeWithContentDescription("Remove Second song from queue").performClick()

        assertEquals(
            listOf("playPause", "next", "previous", "shuffle", "repeat", "jump 1", "remove 1"),
            player.calls,
        )
        compose.onNodeWithContentDescription("Play").assertExists()
    }

    @Test
    fun showsDownloadProgressAndStopsIt() {
        show(Resolving("downloading", "j1", 0.5))
        compose.onNodeWithText("Downloading · 50%").assertExists()
        compose.onNodeWithContentDescription("Download progress").assertExists()
        compose.onNodeWithText("Stop looking").performClick()
        assertEquals(1, stopped)
    }

    @Test
    fun hidesStopWhenTheServerCannot() {
        show(Resolving("searching", "j1"), canStop = false)
        compose.onNodeWithText("Looking for it on Soulseek…").assertExists()
        compose.onNodeWithText("Stop looking").assertDoesNotExist()
    }
}
