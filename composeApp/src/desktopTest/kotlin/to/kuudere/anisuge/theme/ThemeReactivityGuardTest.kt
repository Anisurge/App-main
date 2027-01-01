package com.r3ap3redit.anisurgex.theme

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Guards against a light-theme bug class: a top-level `val X = AppColors.something` is evaluated
 * once, so it never follows a theme switch (cards stay dark while text turns dark). Theme-derived
 * top-level colours must be declared as getters: `val X get() = AppColors.something`.
 */
class ThemeReactivityGuardTest {
    private val themeSources = Regex("""(AppColors\.|MizukiUi\.|MizukiPlayerTokens\.|MizukiInfoTokens\.)""")
    private val topLevelVal = Regex("""^(?:private |internal |public )?val \w+(?::\s*[\w<>?.]+)? = (.*)$""")

    @Test
    fun noStaleTopLevelThemeColours() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "composeApp/src/commonMain") }
            .firstOrNull { it.isDirectory } ?: File("src/commonMain")
        assertTrue(root.isDirectory, "commonMain not found from ${File("").absolutePath}")

        val offenders = root.walkTopDown()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { i, line ->
                    val m = topLevelVal.matchEntire(line) ?: return@mapIndexedNotNull null
                    val expr = m.groupValues[1]
                    // Skip multi-line initialisers and lazy/remembered lambdas.
                    val balanced = expr.count { it == '(' } == expr.count { it == ')' }
                    if (balanced && themeSources.containsMatchIn(expr)) "${file.name}:${i + 1}  $line" else null
                }
            }
            .toList()

        assertTrue(
            offenders.isEmpty(),
            "Top-level theme colours must be getters (val X get() = …), found:\n" + offenders.joinToString("\n"),
        )
    }
}
