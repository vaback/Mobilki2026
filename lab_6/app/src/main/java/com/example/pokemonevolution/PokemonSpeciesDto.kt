package com.example.pokemonevolution

import com.google.gson.annotations.SerializedName

data class PokemonSpeciesDto(
    val name: String,
    @SerializedName("evolution_chain")
    val evolutionChain: EvolutionChainReferenceDto?
)

data class EvolutionChainReferenceDto(
    val url: String
)