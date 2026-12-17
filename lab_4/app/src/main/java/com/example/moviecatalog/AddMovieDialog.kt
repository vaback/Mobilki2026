package com.example.moviecatalog

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun MovieFormDialog(
    onDismiss: () -> Unit,
    onSave: suspend (Movie) -> Unit,
    initialMovie: Movie? = null
) {
    var title by rememberSaveable { mutableStateOf(initialMovie?.title.orEmpty()) }
    var genre by rememberSaveable { mutableStateOf(initialMovie?.genre.orEmpty()) }
    var ratingInput by rememberSaveable {
        mutableStateOf(initialMovie?.rating?.toString().orEmpty())
    }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val rating = ratingInput.trim().toIntOrNull()
    val ratingIsInvalid =
        ratingInput.isNotBlank() && (rating == null || rating !in 1..10)
    val canSave =
        title.isNotBlank() && genre.isNotBlank() && rating != null && rating in 1..10

    AlertDialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        title = {
            Text(if (initialMovie == null) "Добавить фильм" else "Редактировать фильм")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    enabled = !isSaving
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Жанр") },
                    singleLine = true,
                    enabled = !isSaving
                )
                OutlinedTextField(
                    value = ratingInput,
                    onValueChange = { ratingInput = it },
                    label = { Text("Оценка от 1 до 10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = ratingIsInvalid,
                    singleLine = true,
                    enabled = !isSaving
                )
                if (saveError) {
                    Text("Не удалось сохранить фильм. Попробуй ещё раз.")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave && !isSaving,
                onClick = {
                    if (canSave && !isSaving && rating != null) {
                        val movie = Movie(
                            id = initialMovie?.id ?: 0L,
                            title = title.trim(),
                            genre = genre.trim(),
                            rating = rating,
                            isWatched = initialMovie?.isWatched ?: false
                        )
                        isSaving = true
                        saveError = false

                        scope.launch {
                            try {
                                onSave(movie)
                                onDismiss()
                            } catch (error: SQLiteException) {
                                saveError = true
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Отмена")
            }
        }
    )
}