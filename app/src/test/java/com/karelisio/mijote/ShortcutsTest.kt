package com.karelisio.mijote

import android.content.Intent
import android.content.res.XmlResourceParser
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.domain.Incoming
import com.karelisio.mijote.domain.incomingOf
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Launcher shortcuts open MainActivity with mijote:// links that the app routes. */
@RunWith(RobolectricTestRunner::class)
class ShortcutsTest {
    @Test
    fun shortcutsLinkToTheNewRecipeAndTheShoppingList() {
        val context = ApplicationProvider.getApplicationContext<MijoteApp>()
        val parser = context.resources.getXml(R.xml.shortcuts)
        val intents = mutableListOf<Triple<String?, String?, String?>>()
        val android = "http://schemas.android.com/apk/res/android"
        while (parser.next() != XmlResourceParser.END_DOCUMENT) {
            if (parser.eventType == XmlResourceParser.START_TAG && parser.name == "intent") {
                intents += Triple(parser.getAttributeValue(android, "action"), parser.getAttributeValue(android, "data"), parser.getAttributeValue(android, "targetClass"))
            }
        }
        assertEquals(listOf("mijote://recipes/new", "mijote://shopping"), intents.map { it.second })
        intents.forEach { (action, _, target) ->
            assertEquals(Intent.ACTION_VIEW, action)
            assertEquals(MainActivity::class.java.name, target)
        }
        assertEquals(
            listOf(Incoming.Link("/recipes/new"), Incoming.Link("/shopping")),
            intents.map { incomingOf(it.first, null, null, null, null, it.second) },
        )
    }
}
