package com.karelisio.mijote.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.R
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.domain.CookMatch
import com.karelisio.mijote.domain.frequentIngredients
import com.karelisio.mijote.domain.matchRecipes
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RecipeImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CookWithUiState(
    val have: List<String> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val results: List<CookMatch> = emptyList(),
)

/** "What can I cook?" (v1 `CookWithPage`): the ingredients typed are kept for the next visit, as v1. */
class CookWithViewModel(repo: RecipeRepository) : ViewModel() {
    private val have = MutableStateFlow(remembered)

    val state: StateFlow<CookWithUiState> = combine(repo.summaries, have) { all, h ->
        CookWithUiState(h, frequentIngredients(all).filter { it !in h }, matchRecipes(all, h))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CookWithUiState(have = remembered))

    /** One or more ingredients ("œufs, lait"). */
    fun add(raw: String) {
        val items = raw.split(',', ';', '\n').map { it.trim().lowercase() }.filter { it.isNotEmpty() && it !in have.value }.distinct()
        if (items.isNotEmpty()) set(have.value + items)
    }

    fun remove(item: String) = set(have.value - item)

    private fun set(list: List<String>) {
        remembered = list
        have.value = list
    }

    private companion object {
        var remembered: List<String> = emptyList()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookWithScreen(vm: CookWithViewModel, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.cookwith_title)) },
                navigationIcon = { IconButton(onClick = onBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) } },
            )
        },
        snackbarHost = { SnackbarHost(LocalAppSnackbar.current.host) },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "hint") {
                Text(stringResource(R.string.cookwith_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item(key = "input") {
                val submit = {
                    vm.add(input)
                    input = ""
                }
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(stringResource(R.string.cookwith_placeholder)) },
                    leadingIcon = { MIcon(R.drawable.ic_kitchen, null) },
                    trailingIcon = {
                        IconButton(onClick = submit, enabled = input.isNotBlank()) { MIcon(R.drawable.ic_add, stringResource(R.string.common_add)) }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (state.have.isNotEmpty()) {
                item(key = "have") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.have.forEach { h ->
                            InputChip(
                                selected = true,
                                onClick = { vm.remove(h) },
                                label = { Text(h) },
                                trailingIcon = { MIcon(R.drawable.ic_close, stringResource(R.string.common_delete), Modifier.size(InputChipDefaults.IconSize)) },
                            )
                        }
                    }
                }
            }
            if (state.suggestions.isNotEmpty()) {
                item(key = "suggestions") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.cookwith_suggestions), style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.suggestions, key = { it }) { s ->
                                AssistChip(
                                    onClick = { vm.add(s) },
                                    label = { Text(s) },
                                    leadingIcon = { MIcon(R.drawable.ic_add, null, Modifier.size(AssistChipDefaults.IconSize)) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }
            when {
                state.have.isEmpty() -> item(key = "empty") {
                    EmptyState(R.drawable.ic_kitchen, stringResource(R.string.cookwith_empty_title), body = stringResource(R.string.cookwith_empty_body))
                }
                state.results.isEmpty() -> item(key = "no-match") {
                    EmptyState(R.drawable.ic_search_off, stringResource(R.string.cookwith_no_match))
                }
                else -> items(state.results, key = { it.recipe.id }) { m ->
                    MatchRow(m, onClick = { onOpen(m.recipe.id) }, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun MatchRow(m: CookMatch, onClick: () -> Unit, modifier: Modifier) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier,
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RecipeImage(m.recipe.photo, m.recipe.category, Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)), iconSize = 20.dp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(m.recipe.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                LinearProgressIndicator(progress = { m.have.toFloat() / m.total }, modifier = Modifier.fillMaxWidth().height(6.dp))
                Text(
                    pluralStringResource(R.plurals.cookwith_matches, m.total, m.have, m.total) + " · " +
                        if (m.missing.isEmpty()) stringResource(R.string.cookwith_nothing_missing) else stringResource(R.string.cookwith_missing, m.missing.joinToString(", ")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
