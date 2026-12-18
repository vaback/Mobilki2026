package com.example.pokemonevolution

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pokemon_details",
    indices = [Index(value = ["name"])]
)
data class PokemonDetailEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val speciesName: String,
    val spriteUrl: String?,
    val types: String,
    val statsJson: String,
    val cachedAt: Long
)

@Entity(tableName = "pokemon_species")
data class SpeciesEntity(
    @PrimaryKey val speciesName: String,
    val evolutionChainId: Int
)

@Entity(
    tableName = "evolution_chains",
    indices = [Index(value = ["baseName"])]
)
data class EvolutionChainEntity(
    @PrimaryKey val chainId: Int,
    val baseName: String,
    val chainJson: String,
    val cachedAt: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long
)