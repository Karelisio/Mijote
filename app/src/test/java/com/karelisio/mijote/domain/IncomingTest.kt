package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IncomingTest {
    @Test
    fun `reads shared text, a shared picture and a mijote link`() {
        assertEquals(
            Incoming.SharedText("https://www.marmiton.org/r.aspx", "Quiche"),
            incomingOf(ACTION_SEND, "text/plain", "https://www.marmiton.org/r.aspx", "Quiche", null, null),
        )
        assertEquals(Incoming.SharedText("Soupe", ""), incomingOf(ACTION_SEND, "text/plain", "Soupe", null, null, null))
        assertEquals(Incoming.SharedImage("content://media/1"), incomingOf(ACTION_SEND, "image/jpeg", null, null, "content://media/1", null))
        assertEquals(Incoming.Link("/recipes/new"), incomingOf(ACTION_VIEW, null, null, null, null, "mijote://recipes/new"))
        assertEquals(Incoming.Link("/shopping"), incomingOf(ACTION_VIEW, null, null, null, null, "mijote://shopping/"))
    }

    @Test
    fun `ignores a launch, an empty share and an unknown link`() {
        assertNull(incomingOf("android.intent.action.MAIN", null, null, null, null, null))
        assertNull(incomingOf(ACTION_SEND, "text/plain", "  ", null, null, null))
        assertNull(incomingOf(ACTION_SEND, "image/png", null, null, null, null))
        assertNull(incomingOf(ACTION_VIEW, null, null, null, null, "ftp://example.com"))
    }

    @Test
    fun `an incoming item is taken once`() {
        val pending = PendingImport()
        val share = Incoming.SharedText("Soupe", "")
        pending.offer(share)
        assertEquals(share, pending.incoming.value)
        assertTrue(pending.take(share))
        assertFalse(pending.take(share))
        assertNull(pending.incoming.value)
    }
}
