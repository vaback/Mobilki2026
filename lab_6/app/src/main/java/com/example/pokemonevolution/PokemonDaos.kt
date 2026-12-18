package com.example.pokemonevolution

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDetailDao {

    @Query("SELECT * FROM pokemon_details WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PokemonDetailEntity?

    @Query("SELECT * FROM pokemon_details WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pokemon: PokemonDetailEntity)
}

@Dao
interface SpeciesDao {

    @Query("SELECT * FROM pokemon_species WHERE speciesName = :name LIMIT 1")
    suspend fun getByName(name: String): SpeciesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(species: SpeciesEntity)
}

@Dao
interface EvolutionChainDao {

    @Query("SELECT * FROM evolution_chains WHERE chainId = :id LIMIT 1")
    suspend fun getById(id: Int): EvolutionChainEntity?

    @Query("SELECT * FROM evolution_chains WHERE baseName = :name LIMIT 1")
    suspend fun getByBaseName(name: String): EvolutionChainEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chain: EvolutionChainEntity)
}

@Dao
interface SearchHistoryDao {

    @Query(
        "SELECT * FROM search_history " +
                "ORDER BY searchedAt DESC, `query` ASC LIMIT :limit"
    )
    fun observeRecent(limit: Int): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE `query` = :searchQuery")
    suspend fun deleteByQuery(searchQuery: String)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}