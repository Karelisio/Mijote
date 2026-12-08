package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Port of v1 (tag v1.2.0) tests/platform/images.test.ts. */
class ImagesTest {
    private val now = 1_790_000_000_000L
    private val hour = 3600 * 1000L

    @Test
    fun deletesOldImagesThatNoRecipeReferences() {
        val images = listOf(StoredImage("images/old.jpg", now - 3 * ORPHAN_GRACE_MS), StoredImage("images/used.jpg", now - 3 * ORPHAN_GRACE_MS))
        assertEquals(listOf("images/old.jpg"), selectOrphanImages(images, listOf("images/used.jpg"), now))
    }

    @Test
    fun keepsRecentPhotosStillWaitingForTheirRecipe() {
        val images = listOf(StoredImage("images/just-imported.jpg", now - 5000), StoredImage("images/picked-yesterday.jpg", now - 23 * hour))
        assertEquals(emptyList<String>(), selectOrphanImages(images, emptyList(), now))
    }

    @Test
    fun usesA24HourGracePeriod() {
        assertEquals(24 * hour, ORPHAN_GRACE_MS)
        fun at(mtime: Long) = selectOrphanImages(listOf(StoredImage("images/a.jpg", mtime)), emptyList(), now)
        assertEquals(emptyList<String>(), at(now - 24 * hour))
        assertEquals(listOf("images/a.jpg"), at(now - 24 * hour - 1))
    }

    @Test
    fun keepsFilesWithUnknownOrFutureModificationTime() {
        val images = listOf(StoredImage("images/no-mtime.jpg", 0), StoredImage("images/clock-changed.jpg", now + hour))
        assertEquals(emptyList<String>(), selectOrphanImages(images, emptyList(), now))
    }

    @Test
    fun sortsRecipes() {
        val a = RecipeSummary("a", "Bœuf", rating = 3, prepMinutes = 30)
        val b = RecipeSummary("b", "abricots", rating = 5)
        val c = RecipeSummary("c", "Crêpes", rating = 1, prepMinutes = 5, cookMinutes = 10)
        val list = listOf(a, b, c)
        assertEquals(list, sortRecipes(list, RecipeSort.RECENT))
        assertEquals(listOf(b, a, c), sortRecipes(list, RecipeSort.TITLE, java.text.Collator.getInstance(java.util.Locale.FRENCH)))
        assertEquals(listOf(b, a, c), sortRecipes(list, RecipeSort.RATING))
        assertEquals(listOf(c, a, b), sortRecipes(list, RecipeSort.TIME))
    }
}
