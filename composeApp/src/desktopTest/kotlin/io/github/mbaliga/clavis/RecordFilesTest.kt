package io.github.mbaliga.clavis

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import io.github.mbaliga.clavis.core.Clock
import io.github.mbaliga.clavis.core.Copy
import io.github.mbaliga.clavis.core.DayKey
import io.github.mbaliga.clavis.core.Lang
import io.github.mbaliga.clavis.platform.BackupFiles
import io.github.mbaliga.clavis.platform.PlatformServices
import io.github.mbaliga.clavis.resources.Res
import io.github.mbaliga.clavis.store.ClavisStore
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import java.io.File
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The learner's record as a file, and a previous record that could not be read (USABILITY U10). */
@OptIn(ExperimentalTestApi::class, ExperimentalResourceApi::class)
class RecordFilesTest {

    /** Wide enough for the side rail: on a phone the floating dock covers the row `performScrollTo` stops at. */
    private val WIDE = Size(1280f, 1000f)

    private class FakeFiles : BackupFiles {
        var saved: Pair<String, String>? = null
        var toOpen: String? = null
        var saveResult: Boolean? = true
        override suspend fun save(name: String, text: String): Boolean? { if (saveResult == true) saved = name to text; return saveResult }
        override suspend fun open(): String? = toOpen
    }

    private fun store(dir: File, files: BackupFiles?): ClavisStore {
        val base = TestBoot.services(dir)
        val s = ClavisStore(PlatformServices(dirs = base.dirs, name = base.name, backup = files), { Res.readBytes(it) }, clock = Clock { NOW }, random = Random(7), dayKey = DayKey { "2026-9-2" })
        runBlocking { s.boot(TestBoot.loaded) }
        s.state.settings.motion = false
        return s
    }

    private fun onboarded(dir: File, files: BackupFiles?) = store(dir, files).also { it.state.onboarded = true; it.state.ob = 4; it.save(); it.flushSaves() }

    @Test
    fun savingAndOpeningAFileCarriesTheRecordAcross() = runSkikoComposeUiTest(size = WIDE) {
        val files = FakeFiles()
        val a = onboarded(TestBoot.tempDir(), files)
        a.state.pin = "fr"; a.state.view = "set"; a.save()
        setContent { ClavisApp(a, darkOverride = false) }
        onNodeWithTag("data-field").assertDoesNotExist() // the text route waits behind its link
        onNodeWithTag("backup-save").performScrollTo().performClick()
        waitForIdle()
        val (name, text) = assertNotNull(files.saved)
        assertTrue(name.startsWith("clavis-record-2026-") && name.endsWith(".json"), name)
        assertEquals(Copy.BACKUP_SAVED, a.current.toast?.text)

        val b = onboarded(TestBoot.tempDir(), FakeFiles().also { it.toOpen = text })
        runBlocking { b.openBackup() }
        assertNull(b.state.pin, "nothing is replaced before the confirm")
        assertNotNull(b.current.confirm).onConfirm()
        assertEquals("fr", b.state.pin)
    }

    @Test
    fun cancellingSaysNothingAndAFailedSaveSaysSo() {
        val files = FakeFiles().also { it.saveResult = null }
        val s = onboarded(TestBoot.tempDir(), files)
        runBlocking { s.saveBackup("2026-09-02") }
        assertNull(s.current.toast)
        files.saveResult = false
        runBlocking { s.saveBackup("2026-09-02") }
        assertEquals(Copy.BACKUP_NOT_SAVED, s.current.toast?.text)
        runBlocking { s.openBackup() } // cancelled picker
        assertNull(s.current.confirm)
    }

    @Test
    fun aRecordThatCannotBeReadIsKeptAndOfferedUntilDismissed() = runSkikoComposeUiTest(size = Size(412f, 915f)) {
        val dir = TestBoot.tempDir()
        val good = onboarded(dir, null).also { it.state.pin = "it"; it.save(); it.flushSaves() }.exportJson()
        File(dir, "clavis-state.json").writeText("{ not a record")
        val files = FakeFiles()
        val s = store(dir, files)
        val kept = File(assertNotNull(s.current.unreadableCopy))
        assertEquals("{ not a record", kept.readText())
        setContent { ClavisApp(s, darkOverride = false) }
        onNodeWithTag("onboarding").assertExists()
        onNodeWithTag("unreadable-record").assertExists()
        onNodeWithTag("unreadable-retry").performClick()
        waitForIdle()
        assertEquals(Copy.STILL_UNREADABLE, s.current.toast?.text)
        onNodeWithTag("unreadable-save").performClick()
        waitForIdle()
        assertEquals("{ not a record", files.saved?.second)

        // the card outlives a restart, and a copy that can be read after all is put back
        s.flushSaves()
        kept.writeText(good)
        val again = store(dir, null)
        assertEquals(kept, File(assertNotNull(again.current.unreadableCopy))) // as files: Windows accepts either slash
        again.retryUnreadableCopy()
        assertEquals("it", again.state.pin)
        assertNull(again.current.unreadableCopy)
        assertNull(store(dir, null).current.unreadableCopy, "dismissed for good")
        assertTrue(kept.exists(), "the file itself is never deleted")
    }

    @Test
    fun withoutAFilePickerTheTextRouteIsShownAtOnce() = runSkikoComposeUiTest(size = WIDE) {
        val s = onboarded(TestBoot.tempDir(), null).also { it.state.view = "set" }
        setContent { ClavisApp(s, darkOverride = false) }
        onNodeWithTag("backup-save").assertDoesNotExist()
        onNodeWithTag("data-field").assertExists()
        onNodeWithTag("export").performScrollTo().performClick()
        waitForIdle()
        assertEquals(Copy.COPIED, s.current.toast?.text)
    }

    @Test
    fun readingTheImportedRecordKeepsLanguages() {
        val s = onboarded(TestBoot.tempDir(), null)
        val json = s.exportJson()
        s.setLaneMode(Lang("es"), io.github.mbaliga.clavis.core.LaneMode.OFF)
        assertTrue(s.importJson(json))
        assertTrue(Lang("es") in s.engine.activeLanes())
    }
}
