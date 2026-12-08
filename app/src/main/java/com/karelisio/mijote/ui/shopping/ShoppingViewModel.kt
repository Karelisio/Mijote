package com.karelisio.mijote.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.domain.AISLES
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.manualDraft
import com.karelisio.mijote.domain.parseItemAmount
import com.karelisio.mijote.domain.toDraft
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AisleGroup(val aisle: String, val items: List<ShoppingItem>)

data class ShoppingUiState(val loaded: Boolean = false, val items: List<ShoppingItem> = emptyList()) {
    /** Unchecked items by aisle, in walking order; an unknown aisle counts as "other" (v1). */
    val groups: List<AisleGroup> = items.filter { !it.checked }.let { open ->
        AISLES.map { a -> AisleGroup(a, open.filter { it.aisle == a || (it.aisle !in AISLES && a == "other") }) }.filter { it.items.isNotEmpty() }
    }

    /** Checked items, at the bottom ("In the basket"). */
    val checked: List<ShoppingItem> = items.filter { it.checked }
    val remaining: Int = items.size - checked.size

    /** What is still to buy, to share or send to Mago. */
    val openDrafts: List<ShoppingDraft> get() = items.filter { !it.checked }.map { it.toDraft() }
}

class ShoppingViewModel(private val repo: ShoppingRepository) : ViewModel() {
    val state: StateFlow<ShoppingUiState> = repo.items.map { ShoppingUiState(true, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    /** "2 citrons" typed in the field; false when blank. */
    fun add(input: String): Boolean {
        val draft = manualDraft(input) ?: return false
        viewModelScope.launch { repo.addDrafts(listOf(draft)) }
        return true
    }

    fun toggle(item: ShoppingItem) {
        viewModelScope.launch { repo.toggle(item) }
    }

    /** The item editor: blank names are not saved. */
    fun edit(item: ShoppingItem, name: String, amount: String, note: String, aisle: String) {
        if (name.isBlank()) return
        val a = parseItemAmount(amount)
        viewModelScope.launch { repo.update(item.copy(name = name.trim(), quantity = a.quantity, unit = a.unit, note = note.trim(), aisle = aisle)) }
    }

    fun remove(items: List<ShoppingItem>, onRemoved: (List<ShoppingItem>) -> Unit = {}) {
        if (items.isEmpty()) return
        viewModelScope.launch { onRemoved(repo.remove(items)) }
    }

    fun clearChecked(onRemoved: (List<ShoppingItem>) -> Unit) = remove(state.value.checked, onRemoved)

    fun clearAll(onRemoved: (List<ShoppingItem>) -> Unit) = remove(state.value.items, onRemoved)

    fun restore(items: List<ShoppingItem>) {
        viewModelScope.launch { repo.restore(items) }
    }
}
