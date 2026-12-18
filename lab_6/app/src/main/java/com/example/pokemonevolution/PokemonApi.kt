package com.example.pokemonevolution

import retrofit2.http.GET
import retrofit2.http.Path

interface PokemonApi {

    @GET("pokemon/{idOrName}/")
    suspend fun getPokemon(
        @Path("idOrName") idOrName: String
    ): PokemonDto

    @GET("pokemon-species/{idOrName}/")
    suspend fun getSpecies(
        @Path("idOrName") idOrName: String
    ): PokemonSpeciesDto

    @GET("evolution-chain/{id}/")
    suspend fun getEvolutionChain(
        @Path("id") id: Int
    ): EvolutionChainDto
}