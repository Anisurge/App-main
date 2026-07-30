package com.r3ap3redit.anisurgex.utils

/**
 * Flix (9volt) ASS softsubs are full fansub typesets: ~1.5MB, thousands of
 * `\pos`/`\clip` vector drawings, per-letter OP karaoke, and specialty fonts
 * (Hiroshige, Aver, Masqualero, Footlight, FOT-Matisse). On Android mpv those
 * fonts are missing → empty boxes / garbled shapes over the video.
 *
 * This collapses a typeset ASS into a **dialogue-only** softsub:
 * - Keeps real spoken lines (Default / Italics / Top-Alt / Btm-Alt)
 * - Keeps readable Signs *text* (not pure drawings), rebased to bottom Default
 * - Drops vector drawings (`\p1`…), clip-only art, and letter-by-letter OP/ED karaoke
 * - Strips override tags except line breaks; uses a single on-device font face
 */
object AssSoftsubSimplify {
    private val dialogueLine = Regex(
        """^Dialogue:\s*(\d+)\s*,\s*([^,]*),\s*([^,]*),\s*([^,]*),\s*([^,]*),\s*([^,]*),\s*([^,]*),\s*([^,]*),\s*([^,]*),(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val playResX = Regex("""^PlayResX:\s*(\d+)""", RegexOption.IGNORE_CASE)
    private val playResY = Regex("""^PlayResY:\s*(\d+)""", RegexOption.IGNORE_CASE)

    /** Styles that carry real dialogue (not OP/ED karaoke or pure signs art). */
    private val dialogueStyles = setOf(
        "default", "italics", "italic", "top-alt", "btm-alt", "bottom-alt",
        "top", "bottom", "main", "dialogue", "normal",
    )

    /**
     * @return simplified ASS when the input looks like a heavy typeset; otherwise
     * the original (still font-normalized) content.
     */
    fun forMobilePlayer(
        ass: String,
        fontFamily: String = "Noto Sans CJK JP",
    ): String {
        if (!looksLikeHeavyTypeset(ass)) {
            return AssFontNormalize.forDevice(ass, fallback = fontFamily, forceAll = true)
        }

        var resX = 1920
        var resY = 1080
        val kept = mutableListOf<KeptLine>()
        val seen = linkedSetOf<String>() // dedupe identical start+end+text

        for (raw in ass.lineSequence()) {
            val line = raw.trimEnd('\r')
            playResX.find(line)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { resX = it }
            playResY.find(line)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { resY = it }

            val m = dialogueLine.find(line) ?: continue
            val start = m.groupValues[2].trim()
            val end = m.groupValues[3].trim()
            val style = m.groupValues[4].trim()
            val body = m.groupValues[10]
            if (start.isEmpty() || end.isEmpty()) continue

            // Pure vector art / clip drawings — these render as boxes without the
            // original fonts and clip math.
            if (isDrawingHeavy(body)) continue

            val plain = plainText(body)
            if (plain.isBlank()) continue
            // Drop per-letter karaoke crumbs (single glyph / 1–2 chars with \pos)
            if (isKaraokeCrumb(plain, body)) continue

            val styleKey = style.lowercase()
            val isDialogue = styleKey in dialogueStyles ||
                styleKey.startsWith("default") ||
                styleKey.contains("dialogue")
            val isSigns = styleKey.contains("sign") || styleKey.contains("song")
            // OP/ED styles on flix are per-syllable karaoke with \pos — never usable as softsubs.
            val isOpEd = styleKey.startsWith("op") || styleKey.startsWith("ed") ||
                styleKey.contains("opening") || styleKey.contains("ending") ||
                styleKey.contains("karaoke") || styleKey.contains("furigana")
            if (isOpEd) continue

            val durMs = (assTimeToMs(end) - assTimeToMs(start)).coerceAtLeast(0L)
            // Frame-by-frame typesetting (e.g. 40ms Signs flashes) is art, not captions.
            if (!isDialogue && durMs < 400L) continue
            // Very short Default blips are ok; garbage tokens like "P3cmCn8aUpUoDQ" are not.
            if (looksLikeGarbageToken(plain)) continue

            // Keep dialogue always; keep longer signs that still have real words.
            if (!isDialogue && !isSigns) continue
            if (isSigns && plain.replace("\n", " ").trim().length < 3) continue

            val key = "$start|$end|${plain.lowercase()}"
            if (!seen.add(key)) continue

            kept.add(
                KeptLine(
                    start = start,
                    end = end,
                    text = plain.replace("\n", "\\N"),
                    top = styleKey.contains("top"),
                ),
            )
        }

        if (kept.isEmpty()) {
            // Fallback: font-normalize original rather than blank track
            return AssFontNormalize.forDevice(ass, fallback = fontFamily, forceAll = true)
        }

        // Stable chronological order
        kept.sortWith(compareBy({ assTimeToMs(it.start) }, { assTimeToMs(it.end) }))

        return buildCleanAss(kept, resX, resY, fontFamily)
    }

    fun looksLikeHeavyTypeset(ass: String): Boolean {
        var dialogue = 0
        var drawings = 0
        var pos = 0
        var specialtyFn = 0
        for (line in ass.lineSequence()) {
            if (!line.startsWith("Dialogue:", ignoreCase = true)) continue
            dialogue++
            if (line.contains("\\p1") || line.contains("\\p2") || line.contains("\\p3")) drawings++
            if (line.contains("\\pos(") || line.contains("\\move(")) pos++
            if (line.contains("\\fnHiroshige", ignoreCase = true) ||
                line.contains("\\fnAver", ignoreCase = true) ||
                line.contains("\\fnMasqualero", ignoreCase = true) ||
                line.contains("\\fnGrain", ignoreCase = true) ||
                line.contains("Footlight", ignoreCase = true) ||
                line.contains("FOT-Matisse", ignoreCase = true)
            ) {
                specialtyFn++
            }
            if (dialogue > 200 && (drawings > 50 || pos > 100 || specialtyFn > 50)) return true
        }
        // Small files with lots of drawing ratio
        return dialogue >= 30 && (drawings * 2 > dialogue || pos * 2 > dialogue || specialtyFn * 3 > dialogue)
    }

    private data class KeptLine(
        val start: String,
        val end: String,
        val text: String,
        val top: Boolean,
    )

    private fun isDrawingHeavy(body: String): Boolean {
        if (Regex("""\\p[1-9]""").containsMatchIn(body)) return true
        val plain = plainText(body)
        // Drawing path leftovers after tag strip: "m 12.3 45.6 l ..."
        if (Regex("""^m\s+-?\d""").containsMatchIn(plain)) return true
        // Clip-only art with no real words
        if ((body.contains("\\clip(", ignoreCase = true) || body.contains("\\iclip(", ignoreCase = true)) &&
            plain.length < 3
        ) {
            return true
        }
        return false
    }

    private fun isKaraokeCrumb(plain: String, body: String): Boolean {
        val compact = plain.replace("\\N", "").replace("\n", "").trim()
        if (compact.length <= 2 && (body.contains("\\pos(") || body.contains("\\move("))) return true
        // Single romaji syllable spam from OP karaoke
        if (compact.length <= 3 && body.contains("\\t(") && body.contains("\\pos(")) return true
        // Word-fragment karaoke: short token + absolute position (common on flix OP-E)
        if (compact.length <= 6 && body.contains("\\pos(") && body.contains("\\t(")) return true
        return false
    }

    /** Drawing leftovers / random font-subset tokens that aren't real captions. */
    private fun looksLikeGarbageToken(plain: String): Boolean {
        val compact = plain.replace("\\N", "").replace("\n", "").replace(" ", "")
        if (compact.length < 6) return false
        // e.g. "P3cmCn8aUpUoDQ", "!wkQ'e9nQu64r" from vectorized title cards
        val alnum = compact.count { it.isLetterOrDigit() }
        if (alnum < compact.length * 0.7) return false
        val letters = compact.count { it.isLetter() }
        val digits = compact.count { it.isDigit() }
        val upper = compact.count { it.isUpperCase() }
        val lower = compact.count { it.isLowerCase() }
        val vowels = compact.count { it.lowercaseChar() in "aeiou" }
        // Mixed case + digits + low vowels → almost never real English dialogue
        if (digits >= 1 && upper >= 2 && lower >= 2 && vowels * 3 < letters) return true
        if (digits >= 2 && letters >= 6 && vowels * 4 < letters) return true
        return false
    }

    private fun plainText(body: String): String {
        var t = body
        // Remove override blocks
        t = Regex("""\{[^}]*\}""").replace(t, "")
        // ASS escapes
        t = t.replace("\\h", " ")
            .replace("\\n", "\n")
            .replace("\\N", "\n")
            .replace("\\t", "\t")
        // Drawing path garbage that snuck through
        t = Regex("""\bm\s+-?\d[\d.\s\-lLbBcCsS]*""").replace(t, "")
        // Collapse whitespace
        t = t.lines().joinToString("\n") { it.trim() }
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
        return t
    }

    private fun assTimeToMs(t: String): Long {
        // H:MM:SS.cs  (cs = centiseconds)
        val parts = t.trim().split(':', limit = 3)
        if (parts.size < 3) return 0L
        val h = parts[0].toLongOrNull() ?: 0L
        val m = parts[1].toLongOrNull() ?: 0L
        val secParts = parts[2].split('.', limit = 2)
        val s = secParts[0].toLongOrNull() ?: 0L
        val cs = secParts.getOrNull(1)?.padEnd(2, '0')?.take(2)?.toLongOrNull() ?: 0L
        return ((h * 3600 + m * 60 + s) * 1000) + cs * 10
    }

    private fun buildCleanAss(
        lines: List<KeptLine>,
        resX: Int,
        resY: Int,
        fontFamily: String,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("[Script Info]")
        sb.appendLine("ScriptType: v4.00+")
        sb.appendLine("PlayResX: $resX")
        sb.appendLine("PlayResY: $resY")
        sb.appendLine("WrapStyle: 0")
        sb.appendLine("ScaledBorderAndShadow: yes")
        sb.appendLine()
        sb.appendLine("[V4+ Styles]")
        sb.appendLine(
            "Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, " +
                "BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, " +
                "BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding",
        )
        // Readable mobile style — font must exist via SubtitleFontsBootstrap / system.
        sb.appendLine(
            "Style: Default,$fontFamily,52,&H00FFFFFF,&H000000FF,&H00000000,&H80000000," +
                "0,0,0,0,100,100,0,0,1,2.4,1.2,2,60,60,48,1",
        )
        sb.appendLine(
            "Style: Top,$fontFamily,52,&H00FFFFFF,&H000000FF,&H00000000,&H80000000," +
                "0,0,0,0,100,100,0,0,1,2.4,1.2,8,60,60,48,1",
        )
        sb.appendLine()
        sb.appendLine("[Events]")
        sb.appendLine("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text")
        for (line in lines) {
            val style = if (line.top) "Top" else "Default"
            sb.appendLine("Dialogue: 0,${line.start},${line.end},$style,,0,0,0,,${line.text}")
        }
        return sb.toString()
    }
}
