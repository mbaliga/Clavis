package io.github.mbaliga.clavis.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FsrsTest {
    private val stabilities = listOf(0.5, 1.0, 3.7, 10.0, 90.0, 365.0)

    @Test
    fun retrievabilityIsOneImmediatelyAfterReview() {
        for (s in stabilities) {
            assertEquals(1.0, Fsrs.retrievability(0.0, s), 1e-12, "S=$s")
        }
    }

    @Test
    fun retrievabilityIsNinetyPercentAtStability() {
        // The defining property of FSRS stability: recall probability is 0.9 when t == S.
        for (s in stabilities) {
            assertEquals(0.9, Fsrs.retrievability(s, s), 1e-12, "S=$s")
        }
    }

    @Test
    fun retrievabilityDecreasesMonotonically() {
        for (s in stabilities) {
            var previous = Fsrs.retrievability(0.0, s)
            var t = 0.25
            while (t <= 4 * s) {
                val r = Fsrs.retrievability(t, s)
                assertTrue(r < previous, "S=$s t=$t: $r should be < $previous")
                assertTrue(r > 0.0, "S=$s t=$t: $r should stay positive")
                previous = r
                t += 0.25
            }
        }
    }

    @Test
    fun rejectsNonPositiveStability() {
        assertFailsWith<IllegalArgumentException> { Fsrs.retrievability(1.0, 0.0) }
        assertFailsWith<IllegalArgumentException> { Fsrs.retrievability(1.0, -2.0) }
    }

    @Test
    fun versionSeedIsPresent() {
        assertEquals("0.1.0-rc.2", ClavisVersion.NAME)
        // the same rule as gradle/version.gradle.kts, whose number the build puts in the APK
        assertEquals(ClavisVersion.codeOf(ClavisVersion.NAME), ClavisVersion.CODE)
        assertTrue(platformName().isNotBlank())
    }

    @Test
    fun everyCandidateHasItsOwnCodeBelowItsFinal() {
        val inOrder = listOf("0.1.0-alpha.1", "0.1.0-beta.1", "0.1.0-beta.29", "0.1.0-rc.1", "0.1.0-rc.2", "0.1.0", "0.1.1-rc.1", "0.1.1", "0.2.0-alpha.1", "1.0.0")
        assertEquals(inOrder, inOrder.sortedBy { ClavisVersion.codeOf(it) })
        assertEquals(inOrder.size, inOrder.map { ClavisVersion.codeOf(it) }.toSet().size)
        assertEquals(10_062, ClavisVersion.codeOf("0.1.0-rc.2"))
        assertEquals(1_040_799, ClavisVersion.codeOf("1.4.7"))
        assertFailsWith<IllegalArgumentException> { ClavisVersion.codeOf("0.1") }
    }
}
