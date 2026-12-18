package com.example.pokemonevolution

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PokemonDetailEntity::class,
        SpeciesEntity::class,
        EvolutionChainEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pokemonDetailDao(): PokemonDetailDao
    abstract fun speciesDao(): SpeciesDao
    abstract fun evolutionChainDao(): EvolutionChainDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pokemon_evolution.db"
                ).build().also { database ->
                    instance = database
                }
            }
        }
    }
}