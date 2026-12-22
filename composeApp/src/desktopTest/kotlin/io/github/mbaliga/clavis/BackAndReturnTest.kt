package io.github.mbaliga.clavis

import io.github.mbaliga.clavis.core.Branch
import io.github.mbaliga.clavis.core.BranchKind
import io.github.mbaliga.clavis.core.Lang
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** USABILITY U17: back from a secondary screen returns to where it was opened from, not always to Learn. */
class BackAndReturnTest {
    private val es = Lang("es")

    @Test
    fun settingsOpenedFromStoryReturnsToStoryThenToLearn() {
        val s = TestBoot.onboarded()
        s.setView("story"); s.setStoryPage(2)
        s.setView("set")
        s.back()
        assertEquals("story", s.state.view); assertEquals(2, s.state.story.pi)
        s.back()
        assertEquals("learn", s.state.view)
        s.back()
        assertEquals("learn", s.state.view)
    }

    @Test
    fun aDockDestinationIsRememberedAndADockTapStartsAfresh() {
        val s = TestBoot.onboarded()
        s.setView("cosmos"); s.openStoryAt(es, s.corpus.byLang.getValue(es).first())
        assertEquals("story", s.state.view)
        s.back()
        assertEquals("cosmos", s.state.view)
        s.setView("set"); s.setView("languages"); s.setView("you") // the dock: nothing to return to any more
        s.setView("set")
        s.back()
        assertEquals("you", s.state.view)
    }

    @Test
    fun goingRoundInACircleDoesNotGrowTheWayBack() {
        val s = TestBoot.onboarded()
        repeat(4) { s.setView("set"); s.setView("languages") }
        s.back(); assertEquals("set", s.state.view)
        s.back(); assertEquals("learn", s.state.view)
    }

    @Test
    fun sentencesCloseToTheScreenThatOpenedThem() {
        val s = TestBoot.onboarded()
        s.setView("story"); s.openSentences(es)
        assertEquals("media", s.state.view)
        s.back()
        assertNull(s.current.sentencesLane); assertEquals("story", s.state.view)
        s.setView("media"); s.openSentences(es)
        s.back()
        assertNull(s.current.sentencesLane); assertEquals("media", s.state.view)
        val id = s.addMedia("Canción", es, "lrc", listOf("La casa azul"))
        s.openMedia(id)
        s.back()
        assertNull(s.current.mediaOpen); assertEquals("media", s.state.view)
        s.back()
        assertEquals("story", s.state.view)
    }

    @Test
    fun freeReadingTakenFromPathsReturnsToPaths() {
        val s = TestBoot.onboarded()
        s.setView("paths")
        s.takeBranch(Branch(BranchKind.READ, es, 0.0, "Read", "", ""))
        assertEquals("story", s.state.view)
        s.back()
        assertEquals("paths", s.state.view)
    }
}
