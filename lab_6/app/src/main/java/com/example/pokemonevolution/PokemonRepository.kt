package com.example.pokemonevolution

import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

data class PokemonResult(
    val pokemon: PokemonDetailEntity,
    val fromCache: Boolean
)

data class EvolutionStep(
    val name: String,
    val evolvesTo: List<String>
)

class NoEvolutionChainException : Exception("Цепочка эволюции не найдена.")

class PokemonRepository(
    private val api: PokemonApi,
    database: AppDatabase
) {
    private val detailDao = database.pokemonDetailDao()
    private val speciesDao = database.speciesDao()
    private val chainDao = database.evolutionChainDao()
    private val historyDao = database.searchHistoryDao()
    private val gson = Gson()

    suspend fun getPokemon(idOrName: String): PokemonResult {
        val key = normalize(idOrName)

        return loadWithCache(
            fetch = {
                val response = api.getPokemon(key)
                val entry = PokemonDetailEntity(
                    id = response.id,
                    name = response.name,
                    speciesName = response.species.name,
                    spriteUrl = response.sprites.frontDefault,
                    types = gson.toJson(response.types.map { it.type.name }),
                    statsJson = gson.toJson(
                        response.stats.associate { it.stat.name to it.baseStat }
                    ),
                    cachedAt = System.currentTimeMillis()
                )
                detailDao.insert(entry)
                PokemonResult(pokemon = entry, fromCache = false)
            },
            readCache = {
                val id = key.toIntOrNull()
                val cached = if (id != null) {
                    detailDao.getById(id)
                } else {
                    detailDao.getByName(key)
                }
                cached?.let { PokemonResult(pokemon = it, fromCache = true) }
            }
        )
    }

    suspend fun search(query: String): PokemonResult {
        val normalizedQuery = normalize(query)
        val result = getPokemon(normalizedQuery)

        historyDao.insert(
            SearchHistoryEntity(
                query = normalizedQuery,
                searchedAt = System.currentTimeMillis()
            )
        )

        return result
    }

    suspend fun getEvolutionChain(speciesName: String): List<EvolutionStep> {
        val name = normalize(speciesName)
        val cachedSpecies = speciesDao.getByName(name)
        val cachedChain = cachedSpecies?.let { chainDao.getById(it.evolutionChainId) }
            ?: chainDao.getByBaseName(name)

        if (cachedChain != null) {
            return readSteps(cachedChain)
        }

        val species = getSpecies(name)
        val existingChain = chainDao.getById(species.evolutionChainId)

        if (existingChain != null) {
            return readSteps(existingChain)
        }

        val response = api.getEvolutionChain(species.evolutionChainId)
        val steps = flattenChain(response.chain)

        chainDao.insert(
            EvolutionChainEntity(
                chainId = response.id,
                baseName = response.chain.species.name,
                chainJson = gson.toJson(steps),
                cachedAt = System.currentTimeMillis()
            )
        )

        return steps
    }

    fun observeHistory(limit: Int = 20): Flow<List<SearchHistoryEntity>> {
        return historyDao.observeRecent(limit)
    }

    suspend fun deleteHistoryEntry(query: String) {
        historyDao.deleteByQuery(normalize(query))
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }

    private suspend fun getSpecies(name: String): SpeciesEntity {
        return loadWithCache(
            fetch = {
                val response = api.getSpecies(name)
                val chainId = response.evolutionChain?.url
                    ?.trimEnd('/')
                    ?.substringAfterLast('/')
                    ?.toIntOrNull()
                    ?: throw NoEvolutionChainException()

                val entry = SpeciesEntity(
                    speciesName = response.name,
                    evolutionChainId = chainId
                )
                speciesDao.insert(entry)
                entry
            },
            readCache = { speciesDao.getByName(name) }
        )
    }

    private fun flattenChain(root: EvolutionNodeDto): List<EvolutionStep> {
        val steps = mutableListOf<EvolutionStep>()

        fun visit(node: EvolutionNodeDto) {
            steps.add(
                EvolutionStep(
                    name = node.species.name,
                    evolvesTo = node.evolvesTo.map { it.species.name }
                )
            )
            node.evolvesTo.forEach(::visit)
        }

        visit(root)
        return steps
    }

    private fun readSteps(chain: EvolutionChainEntity): List<EvolutionStep> {
        return gson.fromJson(chain.chainJson, Array<EvolutionStep>::class.java).toList()
    }

    private fun normalize(value: String): String {
        return value.trim().lowercase(Locale.ROOT)
    }

    private suspend fun <T : Any> loadWithCache(
        fetch: suspend () -> T,
        readCache: suspend () -> T?
    ): T {
        return try {
            fetch()
        } catch (error: IOException) {
            readCache() ?: throw error
        } catch (error: JsonParseException) {
            readCache() ?: throw error
        } catch (error: HttpException) {
            if (error.code() == 404) throw error
            readCache() ?: throw error
        }
    }
}