package io.github.mbaliga.clavis

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import io.github.mbaliga.clavis.core.Lang
import io.github.mbaliga.clavis.ui.components.PageImages
import io.github.mbaliga.clavis.ui.components.SceneBox
import io.github.mbaliga.clavis.ui.theme.ClavisTheme
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test

/** USABILITY U16: a page that cannot be decoded says so and can be tried again; one still loading does not. */
@OptIn(ExperimentalTestApi::class)
class PageFailureTest {
    private val es = Lang("es")

    @Test
    fun aFailedPageSaysSoAndTryAgainShowsIt() = runSkikoComposeUiTest(size = Size(412f, 915f)) {
        val store = TestBoot.onboarded()
        val scene = TestBoot.clozeSeed(store).scene
        var broken by mutableStateOf(true)
        val images = PageImages({ key -> if (broken) byteArrayOf(1, 2, 3) else store.loader.pageBytes(key) })
        setContent { ClavisTheme(darkTheme = false, reducedMotion = true) { SceneBox(store.corpus, images, scene, es, full = false, mask = null) } }
        waitUntil(timeoutMillis = 30_000) { onAllNodesWithTagPrefix("page-failed").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("balloon-${scene.i}", useUnmergedTree = true).assertExists() // the line itself is still there
        broken = false
        onNodeWithTag("page-retry").performClick()
        waitUntil(timeoutMillis = 30_000) { images.peek(scene.m) != null }
        waitForIdle()
        onNodeWithTag("page-failed").assertDoesNotExist()
    }

    @Test
    fun aPageStillLoadingIsNotAFailure() = runSkikoComposeUiTest(size = Size(412f, 915f)) {
        val store = TestBoot.onboarded()
        val scene = TestBoot.clozeSeed(store).scene
        val never = CompletableDeferred<ByteArray>()
        val images = PageImages({ never.await() })
        setContent { ClavisTheme(darkTheme = false, reducedMotion = true) { SceneBox(store.corpus, images, scene, es, full = true, mask = null) } }
        waitForIdle()
        onNodeWithTag("scene-full").assertExists()
        onNodeWithTag("page-failed").assertDoesNotExist()
    }
}
