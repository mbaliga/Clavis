package io.github.mbaliga.clavis

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.mbaliga.clavis.platform.desktopServices
import io.github.mbaliga.clavis.resources.Res
import io.github.mbaliga.clavis.store.ClavisStore
import org.jetbrains.compose.resources.ExperimentalResourceApi
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.Rectangle

/** The part of the main screen a window can use, in the same units as window sizes; panels and docks excluded. */
private fun usableScreen(): Rectangle = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds

private fun openingSize(): DpSize = usableScreen().let { DpSize(minOf(1100, it.width).dp, minOf(780, it.height).dp) }

@OptIn(ExperimentalResourceApi::class)
fun main() = application {
    val services = remember { desktopServices() }
    val store = remember { ClavisStore(services, readResource = { path -> Res.readBytes(path) }) }
    val icon = remember { runCatching { BitmapPainter(useResource("icons/icon-256.png", ::loadImageBitmap)) }.getOrNull() }
    Window(
        onCloseRequest = { store.flushSaves(); exitApplication() }, // write the learner document before the JVM goes
        title = "Clavis",
        icon = icon,
        state = rememberWindowState(size = remember { openingSize() }),
    ) {
        // OD-12: minimum window 480 × 720 dp renders the compact layout.
        // A screen smaller than that (a phone running the Linux build, a 768-line laptop) keeps the window inside it.
        LaunchedEffect(Unit) { val s = usableScreen(); window.minimumSize = Dimension(minOf(480, s.width), minOf(720, s.height)) }
        ClavisApp(store)
    }
}
