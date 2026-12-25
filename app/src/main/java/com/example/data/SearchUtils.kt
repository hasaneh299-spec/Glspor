package com.example.data

private val ARABIC_DIACRITICS = Regex("[\\u064B-\\u065F\\u0670\\u0640]")

/**
 * Normalizes Arabic and Latin text for forgiving football search:
 * - Lowercases Latin text
 * - Strips Arabic diacritics (tashkeel) and tatweel
 * - Folds Alef variants (أ / إ / آ / ٱ -> ا)
 * - Normalizes Ta Marbuta (ة -> ه), Alef Maqsura (ى -> ي), Hamza carriers (ؤ -> و, ئ -> ي)
 * - Collapses extra whitespace
 */
fun normalizeSearchText(input: String): String {
    if (input.isBlank()) return ""
    val cleaned = ARABIC_DIACRITICS.replace(input.trim().lowercase(), "")
    val sb = StringBuilder(cleaned.length)
    var lastWasSpace = false
    for (ch in cleaned) {
        val mapped = when (ch) {
            'أ', 'إ', 'آ', 'ٱ' -> 'ا'
            'ة' -> 'ه'
            'ى' -> 'ي'
            'ؤ' -> 'و'
            'ئ' -> 'ي'
            else -> ch
        }
        if (mapped.isWhitespace()) {
            if (!lastWasSpace) {
                sb.append(' ')
                lastWasSpace = true
            }
        } else {
            sb.append(mapped)
            lastWasSpace = false
        }
    }
    return sb.toString().trim()
}

fun matchesNormalizedQuery(query: String, vararg candidates: String): Boolean {
    val normQ = normalizeSearchText(query)
    if (normQ.isEmpty()) return true
    val tokens = normQ.split(' ').filter { it.isNotEmpty() }
    val combined = candidates.joinToString(" ") { normalizeSearchText(it) }
    return tokens.all { token -> combined.contains(token) }
}
