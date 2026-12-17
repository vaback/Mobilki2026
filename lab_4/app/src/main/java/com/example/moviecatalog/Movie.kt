package com.example.moviecatalog

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val genre: String,
    val rating: Int,
    val isWatched: Boolean = false
)