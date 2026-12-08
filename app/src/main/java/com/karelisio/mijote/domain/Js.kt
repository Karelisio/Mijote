package com.karelisio.mijote.domain

import java.math.BigDecimal

/*
 * JavaScript compatibility helpers: the v1 parsers were written against JS regular expressions,
 * `String#trim` and `String(number)`; these keep the Kotlin port's outputs identical.
 */

/** The characters JS `\s` and `String#trim` treat as white space (Java's `\s` is ASCII only). */
private const val JS_SPACE = "\\t\\n\\u000B\\f\\r \\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF"
private const val JS_WORD = "A-Za-z0-9_"
private const val JS_BOUNDARY = "(?:(?<=[$JS_WORD])(?![$JS_WORD])|(?<![$JS_WORD])(?=[$JS_WORD]))"

internal fun Char.isJsSpace(): Boolean = when (this) {
    '\t', '\n', '\u000B', '\u000C', '\r', ' ', '\u00A0', '\u1680', '\u2028', '\u2029', '\u202F', '\u205F', '\u3000', '\uFEFF' -> true
    else -> this in '\u2000'..'\u200A'
}

/** JS `String#trim`. */
internal fun String.jsTrim(): String = trim { it.isJsSpace() }

/**
 * A regex with JS semantics (no `u` flag): `\s`, `\d`, `\w`, `\b`, `.` and `$` mean what they mean
 * in JS whatever the platform (Android's ICU engine makes `\d`, `\w`, `\b` Unicode-aware).
 */
internal fun jsRegex(pattern: String, ignoreCase: Boolean = false): Regex {
    val out = StringBuilder()
    var inClass = false
    var i = 0
    while (i < pattern.length) {
        val c = pattern[i]
        if (c == '\\' && i + 1 < pattern.length) {
            val n = pattern[i + 1]
            out.append(
                when (n) {
                    's' -> "[$JS_SPACE]"
                    'S' -> "[^$JS_SPACE]"
                    'd' -> "[0-9]"
                    'D' -> "[^0-9]"
                    'w' -> "[$JS_WORD]"
                    'b' -> if (inClass) "\\x08" else JS_BOUNDARY
                    else -> "\\$n"
                },
            )
            i += 2
            continue
        }
        when {
            c == '[' && !inClass -> {
                inClass = true
                out.append(c)
                i++
                continue
            }
            c == ']' && inClass -> inClass = false
        }
        out.append(
            when {
                // A "[" inside a JS class is literal; in Java it would open a nested class.
                inClass && c == '[' -> "\\["
                inClass -> c.toString()
                c == '.' -> "[^\\n\\r\\u2028\\u2029]"
                c == '$' -> "\\z"
                else -> c.toString()
            },
        )
        i++
    }
    return if (ignoreCase) Regex(out.toString(), RegexOption.IGNORE_CASE) else Regex(out.toString())
}

/** JS `String(n)` for the numbers the app shows (no exponent form): 250 → "250", 1.25 → "1.25". */
internal fun Double.toJsString(): String = when {
    isNaN() -> "NaN"
    isInfinite() -> if (this > 0) "Infinity" else "-Infinity"
    this == 0.0 -> "0"
    else -> BigDecimal(toString()).stripTrailingZeros().toPlainString()
}

/** JS `Math.round`: halves go up (Kotlin's `round` goes to even). */
internal fun jsRound(x: Double): Double = Math.round(x).toDouble()

/** JS `parseInt` of a digit run, clamped to Int instead of overflowing. */
internal fun jsInt(digits: String): Int = digits.toDouble().toInt()

/** JS `encodeURIComponent`. */
internal fun encodeUriComponent(s: String): String = buildString {
    for (b in s.encodeToByteArray()) {
        val c = b.toInt() and 0xff
        val ch = c.toChar()
        if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch in "-_.!~*'()") {
            append(ch)
        } else {
            append('%').append("0123456789ABCDEF"[c shr 4]).append("0123456789ABCDEF"[c and 15])
        }
    }
}
