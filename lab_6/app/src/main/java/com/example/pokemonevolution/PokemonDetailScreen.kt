package com.example.pokemonevolution

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage

@Composable
fun PokemonDetailScreen(
    state: PokemonDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenEvolution: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("Назад")
            }
        }

        when (state) {
            PokemonDetailUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is PokemonDetailUiState.Error -> {
                item {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                item {
                    Button(onClick = onRetry) {
                        Text("Повторить")
                    }
                }
            }

            is PokemonDetailUiState.Ready -> {
                val pokemon = state.result.pokemon

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PokemonSprite(name = pokemon.name, url = pokemon.spriteUrl)
                        Text(
                            text = "${pokemon.name} №${pokemon.id}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        if (state.types.isNotEmpty()) {
                            Text("Типы: ${state.types.joinToString()}")
                        }
                        if (state.result.fromCache) {
                            Text("Из локального кеша")
                        }
                        Button(onClick = { onOpenEvolution(pokemon.speciesName) }) {
                            Text("Эволюция")
                        }
                    }
                }

                if (state.stats.isNotEmpty()) {
                    item {
                        HorizontalDivider()
                    }
                    item {
                        Text(
                            text = "Характеристики",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(state.stats.entries.toList(), key = { it.key }) { stat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(statLabel(stat.key))
                            Text(stat.value.toString())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonSprite(name: String, url: String?) {
    Box(
        modifier = Modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Text("Нет изображения")
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = "Спрайт $name",
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                },
                error = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Нет изображения")
                    }
                }
            )
        }
    }
}

private fun statLabel(name: String): String = when (name) {
    "hp" -> "Здоровье"
    "attack" -> "Атака"
    "defense" -> "Защита"
    "special-attack" -> "Спецатака"
    "special-defense" -> "Спецзащита"
    "speed" -> "Скорость"
    else -> name
}