package com.karelisio.mijote

import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.platform.TextRecognizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** "Share to Mijote" and mijote:// links, at launch (kept until the app is ready) or while it runs. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w600dp-h1600dp")
class IncomingIntentTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: MijoteApp = ApplicationProvider.getApplicationContext()

    private fun shows(@StringRes text: Int) =
        compose.onAllNodes(hasText(app.getString(text), substring = true)).fetchSemanticsNodes().isNotEmpty()

    /** These cases follow the intro (tested in IntroFlowTest). */
    @Before
    fun introSeen() = runBlocking { app.container.settings.finishIntro() }

    private fun send(type: String) = Intent(app, MainActivity::class.java).setAction(Intent.ACTION_SEND).setType(type)

    @Test
    fun aSharedRecipeTextOpensTheReview() {
        val intent = send("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "Ingrédients\n2 œufs\nPréparation\nBattre.")
            .putExtra(Intent.EXTRA_SUBJECT, "Omelette du test")
        ActivityScenario.launch<MainActivity>(intent).use {
            compose.waitUntil(30_000) { shows(R.string.import_review_title) }
            assertEquals("Omelette du test", app.container.pending.draft?.title)
            assertNull(app.container.pending.incoming.value)
        }
    }

    @Test
    fun aSharedPhotoIsReadByTextRecognition() {
        val read = mutableListOf<Uri>()
        app.container.textRecognizer = TextRecognizer { uri ->
            read += uri
            "Gâteau du test\nIngrédients\n200 g de sucre\nPréparation\nCuire."
        }
        val photo = Uri.parse("content://com.example.gallery/photos/7")
        ActivityScenario.launch<MainActivity>(send("image/jpeg").putExtra(Intent.EXTRA_STREAM, photo)).use {
            compose.waitUntil(30_000) { shows(R.string.import_review_title) }
            assertEquals("Gâteau du test", app.container.pending.draft?.title)
            assertEquals(listOf(photo), read)
        }
    }

    @Test
    fun aMijoteLinkReceivedWhileRunningOpensItsScreen() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            compose.waitUntil(30_000) { shows(R.string.nav_recipes) && app.container.startup.value is StartupState.Ready }
            controller.newIntent(Intent(Intent.ACTION_VIEW, Uri.parse("mijote://recipes/new")))
            compose.waitUntil(10_000) { shows(R.string.editor_new_title) }
            assertNull(app.container.pending.incoming.value)
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
