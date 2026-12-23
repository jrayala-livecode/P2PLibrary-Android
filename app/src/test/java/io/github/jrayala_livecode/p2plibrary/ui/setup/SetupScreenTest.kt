package io.github.jrayala_livecode.p2plibrary.ui.setup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.SystemApi
import io.github.jrayala_livecode.p2plibrary.server.ServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import io.github.jrayala_livecode.p2plibrary.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private class FakeStore : ServerStore {
    override val server = MutableStateFlow<ServerUrl?>(null)
    override suspend fun save(url: ServerUrl) {
        server.value = url
    }
}

@RunWith(RobolectricTestRunner::class)
class SetupScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val web = MockWebServer()
    private val store = FakeStore()
    private val factory = ApiFactory(OkHttpClient())
    private val model = SetupViewModel(store, { factory.retrofit(it).create(SystemApi::class.java).health() }, null)

    @Before
    fun setUp() {
        web.start()
        compose.setContent {
            AppTheme {
                val state by model.state.collectAsState()
                SetupScreen(state, model::edit, model::testConnection, { model.save {} })
            }
        }
    }

    @After
    fun tearDown() = web.close()

    private fun type(address: String) =
        compose.onNodeWithContentDescription("Server address").performTextInput(address)

    private fun await(text: String) = compose.waitUntil(10_000) {
        compose.onNodeWithText(text, substring = true).let { node ->
            runCatching { node.assertExists() }.isSuccess
        }
    }

    @Test
    fun testsAndSavesAServer() {
        val body = """{"ok":true,"checks":[{"name":"slskd","ok":true}]}"""
        repeat(2) { web.enqueue(MockResponse(body = body)) }
        type("${web.hostName}:${web.port}")

        compose.onNodeWithText("Test connection").performClick()
        await("Connected.")
        compose.onNodeWithText("Save").performClick()
        compose.waitUntil(10_000) {
            compose.waitForIdle()
            store.server.value != null
        }

        assertEquals("/api/health", web.takeRequest().url.encodedPath)
        assertEquals("http://${web.hostName}:${web.port}/", store.server.value?.base)
    }

    @Test
    fun doesNotSaveAWrongServer() {
        web.enqueue(MockResponse(body = "<html></html>"))
        type("${web.hostName}:${web.port}")

        compose.onNodeWithText("Save").performClick()
        await("not like a P2PLibrary server")

        assertNull(store.server.value)
    }

    @Test
    fun warnsAboutPublicCleartext() {
        type("music.example.org")
        compose.onNodeWithText("public address", substring = true).assertExists()
    }
}
