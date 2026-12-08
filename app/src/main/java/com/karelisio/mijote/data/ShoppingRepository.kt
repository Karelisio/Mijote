package com.karelisio.mijote.data

import androidx.room3.withWriteTransaction
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.addDrafts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The shopping list, as the v1 (tag v1.2.0) store `src/features/shopping/store.ts`, read from Room. */
class ShoppingRepository(private val database: MijoteDatabase, private val clock: () -> Long = System::currentTimeMillis) {
    private val dao = database.dao()

    val items: Flow<List<ShoppingItem>> = database.invalidationTracker.createFlow("shopping_items").map { dao.listShopping() }

    /** Unchecked items (navigation badge, quick settings tile). */
    val remaining: Flow<Int> = items.map { list -> list.count { !it.checked } }.distinctUntilChanged()

    suspend fun remainingCount(): Int = dao.listShopping().count { !it.checked }

    /** Merges drafts into the list; returns how many lines were added or got a new quantity. */
    suspend fun addDrafts(drafts: List<ShoppingDraft>): Int = database.withWriteTransaction {
        val result = addDrafts(dao.listShopping(), drafts, clock())
        dao.upsertShoppingItems(result.changed)
        result.added
    }

    suspend fun toggle(item: ShoppingItem) = dao.setChecked(item.id, if (item.checked) 0 else 1)

    suspend fun update(item: ShoppingItem) = dao.upsertShoppingItems(listOf(item))

    suspend fun remove(items: List<ShoppingItem>): List<ShoppingItem> {
        dao.deleteShoppingItems(items.map { it.id })
        return items
    }

    /** Puts removed items back (Undo). */
    suspend fun restore(items: List<ShoppingItem>) = dao.upsertShoppingItems(items)
}
