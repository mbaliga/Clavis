package io.github.mbaliga.clavis.core

/**
 * Single source of truth for the app version as seen from Kotlin code. `NAME` is the fallback
 * input of `gradle/version.gradle.kts`, which derives every emitted number from it (docs/RELEASE.md
 * §5). `CODE` must equal the Android `versionCode` that script emits for `NAME`, which is [codeOf]:
 *
 *     CODE = MAJOR·1000000 + MINOR·10000 + PATCH·100 + STAGE
 *     STAGE: alpha.N → N, beta.N → 30+N, rc.N → 60+N, final → 99     (0.1.0-rc.2 → 10062, 0.1.0 → 10099)
 *
 * Every candidate gets its own code, below its final's, so each can go to a Play test track and the
 * final still updates it. `FsrsTest` checks the two agree; `./gradlew :composeApp:clavisVersion`
 * prints what the build will emit.
 */
object ClavisVersion {
    const val NAME = "0.1.0-rc.2"
    const val CODE = 10062

    private val SEMVER = Regex("""^(\d+)\.(\d+)\.(\d+)(?:-(alpha|beta|rc)\.([1-9]\d?))?$""")

    /** The Android `versionCode` / iOS build number of [name]; throws when it is not a Clavis version. */
    fun codeOf(name: String): Int {
        val m = requireNotNull(SEMVER.matchEntire(name)) { "'$name' is not MAJOR.MINOR.PATCH[-alpha.N|-beta.N|-rc.N]" }
        val (major, minor, patch, kind, n) = m.destructured
        val stage = when (kind) { "" -> 99; "alpha" -> n.toInt(); "beta" -> 30 + n.toInt(); else -> 60 + n.toInt() }
        return major.toInt() * 1_000_000 + minor.toInt() * 10_000 + patch.toInt() * 100 + stage
    }
}
