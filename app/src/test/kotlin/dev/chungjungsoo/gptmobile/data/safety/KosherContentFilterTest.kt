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
}
