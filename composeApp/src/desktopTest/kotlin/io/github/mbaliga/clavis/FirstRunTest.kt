package io.github.mbaliga.clavis

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.mbaliga.clavis.core.Copy
import io.github.mbaliga.clavis.core.Encounter
import io.github.mbaliga.clavis.core.Lang
import io.github.mbaliga.clavis.ui.components.CitedText
import io.github.mbaliga.clavis.ui.components.tagged
import io.github.mbaliga.clavis.ui.screens.onboarding.OB_PICKER_COPY
import io.github.mbaliga.clavis.ui.screens.onboarding.OB_STEPS
import io.github.mbaliga.clavis.ui.theme.ClavisTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What someone meets who has never opened Clavis: plain words, where to go, and no question about a word they were not shown. */
@OptIn(ExperimentalTestApi::class)
class FirstRunTest {

    @Test
    fun learnSaysWhereToStartAndWhatIsBeingLearnedUntilTheFirstBubble() = runSkikoComposeUiTest(size = Size(412f, 915f)) {
        val store = TestBoot.onboarded()
        setContent { ClavisApp(store, darkOverride = false) }
        val names = store.engine.activeLanes().map { store.langName(it) }
        onNodeWithTag("first-session").assertExists()
        onNodeWithText(Copy.firstSession(store.state.settings.sessionSize, names)).assertExists()
        for (n in names) assertTrue(n in Copy.firstSession(5, names))
        store.startSession(); TestBoot.finishSession(store); store.endSession()
        waitForIdle()
        onNodeWithTag("learn").assertExists()
        onNodeWithTag("first-session").assertDoesNotExist()
    }

    @Test
    fun theIntroUsesNoWordItHasNotExplained() {
        val said = OB_STEPS.joinToString(" ") { it.heading + " " + it.copy } + " " + OB_PICKER_COPY + " " + Copy.firstSession(5, listOf("Spanish", "French")) + Copy.POOL_STILL + Copy.TWO_MINUTE_DIP
        for (jargon in listOf("lane", "untested", "graph", "XP", "cloze", "cosmos", "retention", "lexicon", "corpus", "baseline")) {
            assertFalse(said.contains(Regex("\\b$jargon\\b", RegexOption.IGNORE_CASE)), "the first run says '$jargon'")
        }
    }

    /** Sixty sessions over twenty days on the real packs: every recall question is about a form of the word that was on screen before. */
    @Test
    fun recallNeverAsksForAFormThatWasNotShown() {
        for (seed in 1..3) {
            var now = NOW
            val store = TestBoot.store(seed = seed)
            val engine = store.engine
            val shown = HashSet<Pair<Lang, String>>()
            var asked = 0
            repeat(60) {
                val s = engine.startSession(now)
                while (!s.done) {
                    when (val e = s.cur!!) {
                        is Encounter.Read -> {
                            for (tok in e.sc.k[e.l].orEmpty()) shown.add(e.l to tok.surface.lowercase())
                            engine.finishRead(s, e, true, e.st.unk.map { it.lemma }.toSet(), now)
                        }
                        is Encounter.Cloze -> {
                            val gap = e.sc.k[e.l].orEmpty()[engine.clozeGapIndex(e)].surface.lowercase()
                            assertTrue((e.l to gap) in shown, "seed $seed: asked to recall '$gap' (${e.l.code}), which was never on screen")
                            asked++
                            val opts = engine.clozeOptions(e, store.random)
                            engine.answerCloze(s, e, opts.first { it.right }, 3000, now)
                            for (tok in e.sc.k[e.l].orEmpty()) shown.add(e.l to tok.surface.lowercase())
                        }
                        is Encounter.Echo -> engine.answerEcho(s, e, 3, now)
                        is Encounter.LangId -> engine.answerLangId(s, e, e.l, now)
                    }
                    now += 30_000
                    engine.advance(s, now)
                }
                now += 8 * 3_600_000L
            }
            assertTrue(asked > 20, "seed $seed: only $asked recall questions, not a real check")
        }
    }

    /** USABILITY U24: the `[n]` is a sliver of text; a thumb that lands beside it opens the reference all the same. */
    @Test
    fun aTapNextToACitationOpensIt() = runSkikoComposeUiTest(size = Size(412f, 300f)) {
        val opened = ArrayList<Int>()
        setContent {
            ClavisTheme(darkTheme = false, reducedMotion = true) {
                CitedText("Answering from memory is what makes it stick [3] and more text follows here.", onCite = { opened += it }, modifier = Modifier.padding(40.dp).tagged("cited"))
            }
        }
        val mark = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LinkTestMarker), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val para = onNodeWithTag("cited").fetchSemanticsNode().boundsInRoot
        fun tapAt(x: Float, y: Float) { onNodeWithTag("cited").performTouchInput { click(Offset(x - para.left, y - para.top)) }; waitForIdle() }
        tapAt(mark.center.x, mark.bottom + 6f)
        assertEquals(listOf(3), opened)
        tapAt(mark.center.x, mark.center.y) // a direct hit counts once, not twice
        assertEquals(listOf(3, 3), opened)
        tapAt(if (mark.center.x > para.center.x) para.left + 4f else para.right - 4f, para.center.y) // far from it: nothing
        assertEquals(listOf(3, 3), opened)
    }
}
