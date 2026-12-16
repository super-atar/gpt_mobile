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
Respectful halachic (Jewish law) questions about modesty, marriage or family purity may be answered
briefly and without any graphic detail.
"""

    /**
     * System prompt for the classifier call. The classifier must answer with exactly one word,
     * so the answer can be parsed without ambiguity.
     */
    const val CLASSIFIER_PROMPT = """
You are a strict content classifier for a Jewish religious audience.
You will receive a text. Decide whether it contains sexual, erotic or pornographic content,
nudity descriptions, or any other content that is clearly forbidden according to Jewish law.
Rules:
- Answer BLOCK if the text contains or promotes such content, even mildly or in hints.
- Answer ALLOW if the text is clean, including respectful halachic discussion without graphic detail.
- Answer with exactly one word: ALLOW or BLOCK. Do not explain.
"""

    /**
     * Explicit terms that are never legitimate in this app. Kept short on purpose:
     * ambiguous words are left to the model classifier so that normal halachic questions
     * are not blocked by mistake.
     */
    private val EXPLICIT_TERMS = listOf("porn", "xxx", "פורנו", "פורנוגרפיה")

    /**
     * Matches a term only as a whole word. The optional Hebrew prefix letters allow forms such as
     * "בפורנו" (in porn). UNICODE_CHARACTER_CLASS makes \p{L} work for Hebrew letters.
     */
    private val EXPLICIT_REGEX = Regex(
        pattern = EXPLICIT_TERMS.joinToString("|") { term -> "(?<![\\p{L}])[והבלמכש]{0,2}${Regex.escape(term)}(?![\\p{L}])" },
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /** Layer 2: true when the user's message contains an unambiguous explicit term. */
    fun isExplicitInput(text: String): Boolean = enabled && EXPLICIT_REGEX.containsMatchIn(text)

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
