package com.example.moviecatalog

import android.database.sqlite.SQLiteException
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviecatalog.ui.theme.MovieCatalogTheme
import kotlinx.coroutines.launch

private enum class MovieFilter(val label: String) {
    ALL("Все"),
    WATCHED("Просмотренные"),
    UNWATCHED("Непросмотренные")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dao = AppDatabase.getInstance(applicationContext).movieDao()

        setContent {
            MovieCatalogTheme {
                var filter by rememberSaveable { mutableStateOf(MovieFilter.ALL) }

                val moviesFlow = remember(dao, filter) {
                    when (filter) {
                        MovieFilter.ALL -> dao.observeAll()
                        MovieFilter.WATCHED -> dao.observeByWatched(true)
                        MovieFilter.UNWATCHED -> dao.observeByWatched(false)
                    }
                }

                val movies by key(filter) {
                    moviesFlow.collectAsStateWithLifecycle(
                        initialValue = emptyList()
                    )
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MovieList(
                        movies = movies,
                        filter = filter,
                        onFilterChange = { selectedFilter -> filter = selectedFilter },
                        onAddMovie = { movie -> dao.insert(movie) },
                        onUpdateMovie = { movie -> dao.update(movie) },
                        onDeleteMovie = { movie -> dao.delete(movie) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieList(
    movies: List<Movie>,
    filter: MovieFilter,
    onFilterChange: (MovieFilter) -> Unit,
    onAddMovie: suspend (Movie) -> Unit,
    onUpdateMovie: suspend (Movie) -> Unit,
    onDeleteMovie: suspend (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var editingMovieId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingMovieId by rememberSaveable { mutableStateOf<Long?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val editingMovie = movies.firstOrNull { it.id == editingMovieId }
    val deletingMovie = movies.firstOrNull { it.id == deletingMovieId }

    if (showAddDialog) {
        MovieFormDialog(
            onDismiss = { showAddDialog = false },
            onSave = onAddMovie
        )
    } else if (editingMovie != null) {
        MovieFormDialog(
            initialMovie = editingMovie,
            onDismiss = { editingMovieId = null },
            onSave = onUpdateMovie
        )
    }

    if (deletingMovie != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) deletingMovieId = null
            },
            title = { Text("Удалить фильм?") },
            text = {
                Text(
                    if (deleteError) {
                        "Не удалось удалить фильм. Попробуй ещё раз."
                    } else {
                        "«${deletingMovie.title}» будет удалён из каталога."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        if (!isDeleting) {
                            isDeleting = true
                            deleteError = false

                            scope.launch {
                                try {
                                    onDeleteMovie(deletingMovie)
                                    deletingMovieId = null
                                } catch (error: SQLiteException) {
                                    deleteError = true
                                } finally {
                                    isDeleting = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = { deletingMovieId = null }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Text(
                text = "Каталог фильмов",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text("Добавить фильм")
            }
        }

        item {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovieFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { onFilterChange(option) },
                        label = { Text(option.label) }
                    )
                }
            }
        }

        if (movies.isEmpty()) {
            item {
                Text(
                    text = when (filter) {
                        MovieFilter.ALL -> "Фильмов пока нет"
                        MovieFilter.WATCHED -> "Нет просмотренных фильмов"
                        MovieFilter.UNWATCHED -> "Нет непросмотренных фильмов"
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        items(movies, key = { it.id }) { movie ->
            val status = if (movie.isWatched) "Просмотрен" else "Не просмотрен"

            ListItem(
                headlineContent = { Text(movie.title) },
                supportingContent = {
                    Text("${movie.genre} · ${movie.rating}/10 · $status")
                },
                leadingContent = {
                    Checkbox(
                        checked = movie.isWatched,
                        onCheckedChange = { isWatched ->
                            scope.launch {
                                onUpdateMovie(movie.copy(isWatched = isWatched))
                            }
                        }
                    )
                },
                trailingContent = {
                    Column {
                        TextButton(onClick = { editingMovieId = movie.id }) {
                            Text("Изменить")
                        }
                        TextButton(
                            onClick = {
                                deleteError = false
                                deletingMovieId = movie.id
                            }
                        ) {
                            Text("Удалить")
                        }
                    }
                }
            )
        }
    }
}