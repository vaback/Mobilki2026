package com.example.moviecatalog

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    @Insert
    suspend fun insert(movie: Movie)

    @Update
    suspend fun update(movie: Movie)

    @Delete
    suspend fun delete(movie: Movie)

    @Query("SELECT * FROM movies ORDER BY id DESC")
    fun observeAll(): Flow<List<Movie>>

    @Query("SELECT * FROM movies WHERE isWatched = :watched ORDER BY id DESC")
    fun observeByWatched(watched: Boolean): Flow<List<Movie>>
}