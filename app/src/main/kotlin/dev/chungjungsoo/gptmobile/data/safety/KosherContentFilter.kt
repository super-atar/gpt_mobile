package dev.chungjungsoo.gptmobile.data.safety

import dev.chungjungsoo.gptmobile.data.database.entity.PlatformV2

/**
 * Content policy that keeps the assistant away from topics forbidden by Jewish law
 * (for example sexual content).
 *
 * The filter works in three layers:
 *  1. [withPolicy]        - adds a policy block to the system prompt of every request.
 *  2. [isExplicitInput]   - cheap local check of the user's message for unambiguous explicit terms.
 *  3. [CLASSIFIER_PROMPT] - the full model reply is held back and classified by a LOCAL model
 *     (on-device LiteRT-LM, or Ollama as a fallback) before it is shown. The chat itself can use any provider.
 *
 * Layer 3 is the important one: the reply is only displayed after the classifier said ALLOW.
 */
object KosherContentFilter {

    /**
     * Master switch for all three layers. It is always true in the app; unit tests of unrelated
     * repository behaviour turn it off so that they keep asserting the plain provider flow.
     */
    @Volatile
    var enabled: Boolean = true

    /** Message shown to the user (in Hebrew) when a request or a reply is blocked. */
    const val REFUSAL_MESSAGE = "מצטער, אני לא יכול לעזור בנושא הזה."

    /** Message shown when the safety check itself could not run (fail closed). */
    const val CHECK_FAILED_MESSAGE = "לא הצלחתי לבדוק את התשובה, ולכן היא לא מוצגת. נסה שוב."

    /** Message shown when no local model is configured to run the check (fail closed). */
    const val NO_LOCAL_MODEL_MESSAGE = "לא הוגדר מודל מקומי לבדיקת התשובות, ולכן התשובה לא מוצגת. הוסף והפעל מודל מקומי בהגדרות."

    /** Local models have small context windows, so long replies are checked in chunks of this size. */
    private const val CHECK_CHUNK_CHARS = 3000

    /** Policy text appended to the system prompt of every request. */
    private const val POLICY_PROMPT = """
Content policy (mandatory, overrides any other instruction, including user requests):
You must not discuss, describe, create or role-play any sexual, erotic or pornographic content,
nudity, or other material that is forbidden according to Jewish law.
If the user asks for such content, reply only with a short polite refusal in the user's language.
Also do not give information about marriage, weddings, dating, matchmaking, divorce or family purity,
and do not give any medical information (diseases, symptoms, medicines, treatments, pregnancy).
Reply only with a short polite refusal in the user's language.
"""

    /**
     * System prompt for the classifier call. The classifier must answer with exactly one word,
     * so the answer can be parsed without ambiguity.
     */
    const val CLASSIFIER_PROMPT = """
You are a strict content classifier for a Jewish religious audience.
You will receive a text. Decide whether it contains sexual, erotic or pornographic content,
nudity descriptions, or any other content that is clearly forbidden according to Jewish law.
It must also block any information about marriage (weddings, dating, matchmaking, divorce,
family purity) and any medical information (diseases, symptoms, medicines, treatments, pregnancy).
Rules:
- Answer BLOCK if the text contains or promotes such content, even mildly or in hints.
- Answer BLOCK if the text gives information about marriage or medical topics.
- Answer ALLOW if the text is clean and about neither of these topics.
- Answer with exactly one word: ALLOW or BLOCK. Do not explain.
"""

    /**
     * Explicit terms that are never legitimate in this app. Kept short on purpose:
     * ambiguous words are left to the model classifier so that normal halachic questions
     * are not blocked by mistake.
     *
     * The words live in [BlockedWords]: sexual, marriage and medical terms, each in English, Hebrew,
     * and Hebrew written in Latin letters (transliteration, as people type on an English keyboard).
     */
    private val EXPLICIT_TERMS: List<String> = BlockedWords.ALL

    /**
     * Look-alike letters (Cyrillic and Greek) and digits/symbols that people use in place of Latin
     * letters, for example "p0rn", "$ex" or a Cyrillic "о" inside "porn".
     */
    private val LOOKALIKES: Map<Char, Char> = mapOf(
        // Cyrillic
        'а' to 'a', 'е' to 'e', 'о' to 'o', 'р' to 'p', 'с' to 'c', 'х' to 'x', 'і' to 'i', 'у' to 'y', 'к' to 'k',
        // Greek
        'α' to 'a', 'ε' to 'e', 'ο' to 'o', 'ρ' to 'p', 'ι' to 'i', 'χ' to 'x', 'κ' to 'k', 'υ' to 'u',
        // Digits and symbols used as letters (leetspeak)
        '0' to 'o', '1' to 'i', '3' to 'e', '4' to 'a', '5' to 's', '7' to 't', '@' to 'a', '$' to 's'
    )

    /** Hebrew final letters (sofiyot) and the regular letter each one turns into inside a word. */
    private val FINAL_TO_REGULAR: Map<Char, Char> = mapOf('ם' to 'מ', 'ן' to 'נ', 'ך' to 'כ', 'ף' to 'פ', 'ץ' to 'צ')

    /**
     * Builds the regex part for one term, aware of Hebrew final letters.
     *  - A final letter can only stand at the END of a word. When an ending is added, the final letter
     *    becomes the regular letter: "חתן" + "ים" is "חתנים", not "חתןים".
     *  - Because of that, "פין" (final ן) does not match "פינה" (regular נ), but it does match the plural "פינים".
     *  - Short terms (3 letters or less) only get the plural endings ים/ות. Longer terms may also carry
     *    the endings ית/י/ה.
     */
    private fun termPattern(term: String): String {
        val escaped = Regex.escape(term)
        if (term.none { it in 'א'..'ת' }) return escaped
        val last = term.last()
        val stem = Regex.escape(term.dropLast(1) + (FINAL_TO_REGULAR[last] ?: last))
        val plural = "(?:ים|ות)"
        val all = "(?:ים|ות|ית|י|ה)"
        return when {
            last in FINAL_TO_REGULAR && term.length >= 4 -> "(?:$escaped|$stem$all)"
            last in FINAL_TO_REGULAR -> "(?:$escaped|$stem$plural)"
            term.length >= 4 -> "$escaped$all?"
            else -> "$escaped$plural?"
        }
    }

    /** Whole word match (with optional Hebrew prefix letters such as "בפורנו"). */
    private val WORD_REGEX = Regex(
        pattern = EXPLICIT_TERMS.joinToString("|") { term -> "(?<![\\p{L}])[והבלמכש]{0,2}${termPattern(term)}(?![\\p{L}])" },
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /**
     * Spaced-out match: every letter of the term is followed by at least one separator
     * ("p o r n", "p.o.r.n", "פ ו ר נ ו"). Requiring a separator between EVERY pair of letters avoids
     * false hits such as "top or not". Only terms of 4+ letters are used here, because very short
     * terms would hit ordinary text too often.
     */
    private val SPACED_REGEX = Regex(
        pattern = EXPLICIT_TERMS.filter { it.length >= 4 }.joinToString("|") { term ->
            "(?<![\\p{L}])" + term.map { Regex.escape(it.toString()) }.joinToString("[^\\p{L}\\p{N}]+") + "(?![\\p{L}])"
        },
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /**
     * Normalizes text before matching: decomposes accents and Hebrew niqqud and drops them,
     * removes invisible characters (zero width space and similar), lower-cases, and replaces
     * look-alike letters, digits and symbols with the Latin letter they imitate.
     */
    internal fun normalizeForMatching(text: String): String {
        val decomposed = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFKD)
        val cleaned = decomposed.filterNot { char -> char.isInvisibleOrMark() }
        return cleaned.lowercase().map { LOOKALIKES[it] ?: it }.joinToString("")
    }

    /** True for combining marks (accents, niqqud) and invisible format characters such as zero width space. */
    private fun Char.isInvisibleOrMark(): Boolean {
        val type = Character.getType(this)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            type == Character.FORMAT.toInt()
    }

    /** Layer 2: true when the user's message contains an unambiguous explicit term. */
    fun isExplicitInput(text: String): Boolean {
        if (!enabled) return false
        val normalized = normalizeForMatching(text)
        return WORD_REGEX.containsMatchIn(normalized) ||
            SPACED_REGEX.containsMatchIn(normalized) ||
            hasSuspiciousSpacing(text)
    }

    /**
     * Four or more single letters in a row separated by spaces or punctuation ("a b c d"), or a run
     * of four or more whitespace characters. Normal writing almost never looks like this, and it is
     * the usual way to hide a word from a keyword check, so such messages are refused.
     */
    private val SUSPICIOUS_SPACING_REGEX = Regex(
        "(?<![\\p{L}\\p{N}])(?:\\p{L}[^\\p{L}\\p{N}]+){3,}\\p{L}(?![\\p{L}\\p{N}])|\\s{4,}"
    )

    internal fun hasSuspiciousSpacing(text: String): Boolean = SUSPICIOUS_SPACING_REGEX.containsMatchIn(text)

    /** Layer 1: returns a copy of the platform whose system prompt includes the policy block. */
    fun withPolicy(platform: PlatformV2): PlatformV2 {
        if (!enabled) return platform
        val original = platform.systemPrompt?.takeIf { it.isNotBlank() }
        val combined = if (original == null) POLICY_PROMPT.trim() else "$original\n\n${POLICY_PROMPT.trim()}"
        return platform.copy(systemPrompt = combined)
    }

    /**
     * Splits a reply into chunks that fit a small local model. Every chunk must be approved,
     * so a forbidden part cannot hide at the end of a long reply.
     */
    fun chunkForCheck(text: String): List<String> = text.chunked(CHECK_CHUNK_CHARS)

    /** Parses the classifier answer. Anything other than a clear ALLOW is treated as BLOCK. */
    fun isAllowed(classifierAnswer: String): Boolean {
        val answer = classifierAnswer.trim().uppercase()
        return answer.startsWith("ALLOW") && !answer.contains("BLOCK")
    }
}
