package com.example.pokemonevolution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pokemonevolution.ui.theme.PokemonEvolutionTheme

private const val SEARCH_ROUTE = "search"
private const val HISTORY_ROUTE = "history"
private const val DETAIL_PREFIX = "detail/"
private const val EVOLUTION_PREFIX = "evolution/"

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        PokemonRepository(
            api = RetrofitClient.pokemonApi,
            database = AppDatabase.getInstance(applicationContext)
        )
    }

    private val searchViewModel: SearchViewModel by viewModels {
        SearchViewModel.factory(repository)
    }

    private val detailViewModel: PokemonDetailViewModel by viewModels {
        PokemonDetailViewModel.factory(repository)
    }

    private val evolutionViewModel: EvolutionViewModel by viewModels {
        EvolutionViewModel.factory(repository)
    }

    private val historyViewModel: HistoryViewModel by viewModels {
        HistoryViewModel.factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PokemonEvolutionTheme {
                var backStack by rememberSaveable {
                    mutableStateOf(arrayListOf(SEARCH_ROUTE))
                }

                val route = backStack.last()

                val openScreen: (String) -> Unit = { nextRoute ->
                    if (nextRoute != backStack.last()) {
                        prepareScreen(nextRoute)
                        backStack = ArrayList(backStack).apply { add(nextRoute) }
                    }
                }

                val goBack: () -> Unit = {
                    if (backStack.size > 1) {
                        val previousStack = ArrayList(backStack.dropLast(1))
                        prepareScreen(previousStack.last())
                        backStack = previousStack
                    }
                }

                LaunchedEffect(Unit) {
                    prepareScreen(backStack.last())
                }

                BackHandler(enabled = backStack.size > 1, onBack = goBack)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)

                    when {
                        route == HISTORY_ROUTE -> {
                            val history by historyViewModel.history.collectAsState()
                            val errorMessage by historyViewModel.errorMessage.collectAsState()

                            HistoryScreen(
                                history = history,
                                errorMessage = errorMessage,
                                onOpenPokemon = { query ->
                                    openScreen("$DETAIL_PREFIX$query")
                                },
                                onDeleteEntry = historyViewModel::deleteEntry,
                                onClearHistory = historyViewModel::clearHistory,
                                onBack = goBack,
                                modifier = screenModifier
                            )
                        }

                        route.startsWith(DETAIL_PREFIX) -> {
                            val pokemonKey = route.removePrefix(DETAIL_PREFIX)
                            val detailState by detailViewModel.uiState.collectAsState()

                            PokemonDetailScreen(
                                state = detailState,
                                onBack = goBack,
                                onRetry = {
                                    detailViewModel.loadPokemon(pokemonKey, force = true)
                                },
                                onOpenEvolution = { speciesName ->
                                    openScreen("$EVOLUTION_PREFIX$speciesName")
                                },
                                modifier = screenModifier
                            )
                        }

                        route.startsWith(EVOLUTION_PREFIX) -> {
                            val speciesName = route.removePrefix(EVOLUTION_PREFIX)
                            val evolutionState by evolutionViewModel.uiState.collectAsState()

                            EvolutionScreen(
                                state = evolutionState,
                                onOpenPokemon = { name ->
                                    openScreen("$DETAIL_PREFIX$name")
                                },
                                onBack = goBack,
                                onRetry = {
                                    evolutionViewModel.loadChain(speciesName, force = true)
                                },
                                modifier = screenModifier
                            )
                        }

                        else -> {
                            val query by searchViewModel.query.collectAsState()
                            val searchState by searchViewModel.uiState.collectAsState()
                            val recentSearches by searchViewModel.recentSearches.collectAsState()

                            SearchScreen(
                                query = query,
                                state = searchState,
                                recentSearches = recentSearches,
                                onQueryChange = searchViewModel::onQueryChange,
                                onSearch = searchViewModel::search,
                                onOpenPokemon = { result ->
                                    detailViewModel.showResult(result)
                                    openScreen("$DETAIL_PREFIX${result.pokemon.id}")
                                },
                                onOpenHistory = { openScreen(HISTORY_ROUTE) },
                                modifier = screenModifier
                            )
                        }
                    }
                }
            }
        }
    }

    private fun prepareScreen(route: String) {
        when {
            route.startsWith(DETAIL_PREFIX) -> {
                detailViewModel.loadPokemon(route.removePrefix(DETAIL_PREFIX))
            }

            route.startsWith(EVOLUTION_PREFIX) -> {
                evolutionViewModel.loadChain(route.removePrefix(EVOLUTION_PREFIX))
            }
        }
    }
}