package com.karelisio.mijote.platform

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.domain.sampleRecipes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecipeCardTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun cardIsA1080x1350PngInTheSharedCache() {
        val recipe = sampleRecipes("fr", 1_000).first().copy(photo = "images/missing.jpg", rating = 4)
        val colors = CardColors(0xFFFFF8F6.toInt(), 0xFF231A16.toInt(), 0xFF53433D.toInt(), 0xFF9A4521.toInt(), 0xFFFFDBCD.toInt(), 0xFF7B2E0C.toInt())
        val file = renderRecipeCard(context, recipe, 8, "fr", colors)
        assertTrue(file.path.startsWith(context.cacheDir.path + "/share/"))
        assertTrue(file.name.endsWith(".png"))
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        assertEquals(1080, bounds.outWidth)
        assertEquals(1350, bounds.outHeight)
    }
}
