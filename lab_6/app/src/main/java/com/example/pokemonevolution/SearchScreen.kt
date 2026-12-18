package com.example.pokemonevolution

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun SearchScreen(
    query: String,
    state: SearchUiState,
    recentSearches: List<SearchHistoryEntity>,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onOpenPokemon: (PokemonResult) -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val isLoading = state == SearchUiState.Loading
    val canSearch = query.isNotBlank() && !isLoading

    val submitSearch = {
        if (canSearch) {
            focusManager.clearFocus()
            onSearch(query)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Поиск покемона",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            TextButton(
                onClick = {
                    focusManager.clearFocus()
                    onOpenHistory()
                }
            ) {
                Text("История поиска")
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Имя или номер") },
                placeholder = { Text("Например, charmander") },
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(onClick = submitSearch, enabled = canSearch) {
                Text("Найти")
            }
        }

        when (state) {
            SearchUiState.Idle -> Unit

            SearchUiState.Loading -> {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            is SearchUiState.Found -> {
                item {
                    val pokemon = state.result.pokemon

                    Card(
                        onClick = { onOpenPokemon(state.result) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${pokemon.name} №${pokemon.id}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (state.result.fromCache) {
                                Text("Из локального кеша")
                            }
                            Text(
                                text = "Открыть карточку",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            is SearchUiState.Error -> {
                item {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (recentSearches.isNotEmpty()) {
            item {
                Text(
                    text = "Недавние поиски",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(recentSearches, key = { it.query }) { entry ->
                TextButton(
                    onClick = {
                        focusManager.clearFocus()
                        onSearch(entry.query)
                    },
                    enabled = !isLoading
                ) {
                    Text(entry.query)
                }
            }
        }
    }
}