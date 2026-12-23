package io.github.jrayala_livecode.p2plibrary.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.foundation.layout.Column
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.selection.BulkAction
import io.github.jrayala_livecode.p2plibrary.ui.selection.LocalSelection
import io.github.jrayala_livecode.p2plibrary.ui.selection.Selection
import io.github.jrayala_livecode.p2plibrary.ui.selection.SelectionBar
import io.github.jrayala_livecode.p2plibrary.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SelectionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longPressPicksSeveralAndRunsABulkAction() {
        val selection = Selection()
        val tracks = listOf(TrackItem("1", "One", "A"), TrackItem("2", "Two", "A"))
        var queued = emptyList<String>()
        compose.setContent {
            AppTheme {
                CompositionLocalProvider(LocalSelection provides selection) {
                    Column {
                        tracks.forEachIndexed { i, t -> TrackRow(t) { tracks to i } }
                        SelectionBar(selection, listOf(BulkAction("Queue") { picked -> queued = picked.map { it.title } }))
                    }
                }
            }
        }
        compose.onNodeWithText("One").performTouchInput { longClick() }
        compose.onNodeWithText("Two").performClick()
        compose.onNodeWithText("2 selected").assertExists()
        compose.onNodeWithText("Queue").performClick()

        assertEquals(listOf("One", "Two"), queued)
        assertFalse(selection.active)
        compose.onNodeWithContentDescription("Clear selection").assertDoesNotExist()
    }
}
