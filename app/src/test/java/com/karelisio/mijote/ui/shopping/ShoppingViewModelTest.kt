package com.karelisio.mijote.ui.shopping

import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.ui.recipes.ViewModelTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShoppingViewModelTest : ViewModelTest() {
    private val shopping by lazy { ShoppingRepository(database) }

    private fun vm() = track(ShoppingViewModel(shopping))

    private fun ShoppingUiState.names() = items.map { it.name }

    @Test
    fun typedItemsAreParsedMergedAndGroupedByAisle() {
        val vm = vm()
        vm.state.await { it.loaded && it.items.isEmpty() }
        assertTrue(vm.add("2 citrons"))
        vm.state.await { it.items.size == 1 }
        assertTrue(vm.add("500 g de farine"))
        assertTrue(vm.add("1 citron"))
        assertFalse(vm.add("   "))
        val s = vm.state.await { it.items.size == 2 && it.items[0].quantity == 3.0 }
        assertEquals(listOf("produce", "pantry"), s.groups.map { it.aisle })
        assertEquals(2, s.remaining)
    }

    @Test
    fun checkedItemsGoToTheBottomAndCanBeCleared() {
        runBlocking {
            shopping.addDrafts(listOf(ShoppingDraft("lait", 1.0, "l"), ShoppingDraft("pommes", 4.0, ""), ShoppingDraft("savon", null, "", aisle = "inconnu")))
        }
        val vm = vm()
        val s = vm.state.await { it.items.size == 3 }
        // An unknown aisle is listed under "other".
        assertEquals(listOf("produce", "dairy", "other"), s.groups.map { it.aisle })
        vm.toggle(s.items.first { it.name == "lait" })
        val toggled = vm.state.await { it.checked.size == 1 }
        assertEquals(listOf("lait"), toggled.checked.map { it.name })
        assertEquals(listOf("pommes", "savon"), toggled.groups.flatMap { g -> g.items.map { it.name } })
        assertEquals(2, toggled.remaining)
        assertEquals(listOf("pommes", "savon"), toggled.openDrafts.map { it.name })

        val removed = awaitCallback<List<ShoppingItem>> { vm.clearChecked(it) }
        assertEquals(listOf("lait"), removed.map { it.name })
        vm.state.await { it.items.size == 2 && it.checked.isEmpty() }
        vm.restore(removed)
        assertEquals(listOf("lait", "pommes", "savon"), vm.state.await { it.items.size == 3 }.names())
    }

    @Test
    fun itemsAreEditedAndDeleted() {
        runBlocking { shopping.addDrafts(listOf(ShoppingDraft("farine", 250.0, "g"))) }
        val vm = vm()
        val item = vm.state.await { it.items.size == 1 }.items.single()
        vm.edit(item, "  ", "1 kg", "", "pantry") // blank name: not saved
        vm.edit(item, " Farine T65 ", "1,5 kg", " bio ", "bakery")
        val edited = vm.state.await { it.items.single().name == "Farine T65" }.items.single()
        assertEquals(item.copy(name = "Farine T65", quantity = 1.5, unit = "kg", note = "bio", aisle = "bakery"), edited)

        val removed = awaitCallback<List<ShoppingItem>> { vm.remove(listOf(edited), it) }
        vm.state.await { it.items.isEmpty() }
        vm.restore(removed)
        vm.state.await { it.items.size == 1 }
        val all = awaitCallback<List<ShoppingItem>> { vm.clearAll(it) }
        assertEquals(1, all.size)
        vm.state.await { it.items.isEmpty() }
    }
}
