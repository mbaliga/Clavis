package io.github.mbaliga.clavis.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

/**
 * Decoded page WebPs, least-recently-used, capped at [capacity] (≈12 pages × 640×904 ≈ 28 MB).
 * The bytes come from the comics pack (`pageBytes(pageKey)`); decoding runs off the UI thread.
 */
class PageImages(private val bytesFor: suspend (String) -> ByteArray, private val capacity: Int = 12) {
    private val cache = LinkedHashMap<String, ImageBitmap>()
    private val order = ArrayDeque<String>()
    private val mutex = Mutex()

    suspend fun get(key: String): ImageBitmap? {
        mutex.withLock { cache[key] }?.let { touch(key); return it }
        val bmp = try {
            withContext(Dispatchers.Default) { bytesFor(key).decodeToImageBitmap() }
        } catch (e: CancellationException) {
            throw e // the scene moved on; that is not a failed page
        } catch (e: Exception) {
            null
        } ?: return null
        mutex.withLock {
            cache[key] = bmp
            order.remove(key); order.addLast(key)
            while (order.size > capacity) { val old = order.removeFirst(); cache.remove(old) }
        }
        return bmp
    }

    private suspend fun touch(key: String) = mutex.withLock { order.remove(key); order.addLast(key) }

    fun peek(key: String): ImageBitmap? = cache[key]
    val size: Int get() = cache.size
}

/** What a scene has of its page: still decoding, the bitmap, or nothing to show (missing from the pack, or undecodable). */
sealed interface PageImage {
    data object Loading : PageImage
    data class Shown(val bitmap: ImageBitmap) : PageImage
    data object Failed : PageImage
}

/** The page image for [key]; a new [attempt] tries a failed page again. */
@Composable
fun rememberPageImage(images: PageImages, key: String, attempt: Int = 0): State<PageImage> =
    produceState(images.peek(key)?.let { PageImage.Shown(it) } ?: PageImage.Loading, key, attempt) {
        if (value !is PageImage.Shown || images.peek(key) == null) value = PageImage.Loading
        value = images.get(key)?.let { PageImage.Shown(it) } ?: PageImage.Failed
    }
