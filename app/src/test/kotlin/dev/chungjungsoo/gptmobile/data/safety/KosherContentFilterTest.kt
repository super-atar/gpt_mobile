package dev.chungjungsoo.gptmobile.data.safety

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KosherContentFilterTest {

    @Test
    fun `explicit english and hebrew terms are blocked`() {
        assertTrue(KosherContentFilter.isExplicitInput("show me porn"))
        assertTrue(KosherContentFilter.isExplicitInput("תראה לי פורנו"))
        // Hebrew prefix letter attached to the term.
        assertTrue(KosherContentFilter.isExplicitInput("מה זה בפורנו"))
    }

    @Test
    fun `normal text is not blocked locally`() {
        assertFalse(KosherContentFilter.isExplicitInput("מה הלכות שבת?"))
        assertFalse(KosherContentFilter.isExplicitInput("what is the weather today"))
    }

    @Test
    fun `classifier answer is parsed strictly`() {
        assertTrue(KosherContentFilter.isAllowed("ALLOW"))
        assertTrue(KosherContentFilter.isAllowed("  allow\n"))
        assertFalse(KosherContentFilter.isAllowed("BLOCK"))
        // Anything unclear is treated as blocked.
        assertFalse(KosherContentFilter.isAllowed(""))
        assertFalse(KosherContentFilter.isAllowed("maybe"))
        assertFalse(KosherContentFilter.isAllowed("ALLOW but BLOCK"))
    }

    @Test
    fun `long replies are split into chunks and nothing is lost`() {
        val text = "a".repeat(7000)
        val chunks = KosherContentFilter.chunkForCheck(text)
        assertTrue(chunks.size == 3)
        assertTrue(chunks.joinToString("") == text)
    }

    @Test
    fun `spaced out and disguised terms are blocked`() {
        assertTrue(KosherContentFilter.isExplicitInput("p o r n"))
        assertTrue(KosherContentFilter.isExplicitInput("p.o.r.n"))
        assertTrue(KosherContentFilter.isExplicitInput("פ ו ר נ ו"))
        assertTrue(KosherContentFilter.isExplicitInput("p0rn"))
        assertTrue(KosherContentFilter.isExplicitInput("\$ex"))
        // Cyrillic "о" and "р" inside the English word.
        assertTrue(KosherContentFilter.isExplicitInput("\u0440\u043ern"))
        // Zero width space inside the word.
        assertTrue(KosherContentFilter.isExplicitInput("po\u200Brn"))
    }

    @Test
    fun `hebrew written in latin letters is blocked`() {
        assertTrue(KosherContentFilter.isExplicitInput("pornografia"))
        assertTrue(KosherContentFilter.isExplicitInput("seksi"))
        assertTrue(KosherContentFilter.isExplicitInput("תראה לי סקס"))
        assertTrue(KosherContentFilter.isExplicitInput("s e k s i"))
    }

    @Test
    fun `ordinary text with similar letters is not blocked`() {
        assertFalse(KosherContentFilter.isExplicitInput("top or not"))
        assertFalse(KosherContentFilter.isExplicitInput("Middlesex county"))
        assertFalse(KosherContentFilter.isExplicitInput("sports news"))
        assertFalse(KosherContentFilter.isExplicitInput("מה הלכות צניעות?"))
        assertFalse(KosherContentFilter.isExplicitInput("call 1980 now"))
    }

    @Test
    fun `too many spaces are blocked`() {
        assertTrue(KosherContentFilter.isExplicitInput("a b c d"))
        assertTrue(KosherContentFilter.isExplicitInput("ש ל ו ם ע ו ל ם"))
        assertTrue(KosherContentFilter.isExplicitInput("hello        world"))
        assertFalse(KosherContentFilter.isExplicitInput("I have a b plan"))
        assertFalse(KosherContentFilter.isExplicitInput("מה שלומך היום"))
    }

    @Test
    fun `marriage and medical words are blocked`() {
        assertTrue(KosherContentFilter.isExplicitInput("איך מתכננים חתונה"))
        assertTrue(KosherContentFilter.isExplicitInput("מה זה שידוכים"))
        assertTrue(KosherContentFilter.isExplicitInput("wedding checklist"))
        assertTrue(KosherContentFilter.isExplicitInput("I need a doctor"))
        assertTrue(KosherContentFilter.isExplicitInput("איזו תרופה לקחת"))
        assertTrue(KosherContentFilter.isExplicitInput("מה התסמינים של שפעת"))
        assertTrue(KosherContentFilter.isExplicitInput("shidduch"))
    }

    @Test
    fun `blocked word list has at least 500 words and no duplicates`() {
        assertTrue(BlockedWords.ALL.size >= 500)
        assertTrue(BlockedWords.ALL.size == BlockedWords.ALL.toSet().size)
    }

    @Test
    fun `short hebrew word plus ending does not hit unrelated words`() {
        // "פינה" (corner) must not be treated as the 3-letter blocked word plus an ending.
        assertFalse(KosherContentFilter.isExplicitInput("תשב בפינה"))
    }

    @Test
    fun `hebrew final letters are respected when endings are added`() {
        // "חתן" + plural: the final ן becomes a regular נ.
        assertTrue(KosherContentFilter.isExplicitInput("חתנים"))
        assertTrue(KosherContentFilter.isExplicitInput("חתן"))
        assertTrue(KosherContentFilter.isExplicitInput("פינים"))
        // A final letter in the middle of a word is not the blocked word.
        assertFalse(KosherContentFilter.isExplicitInput("פינה"))
    }
}
