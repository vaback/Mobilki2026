package com.example.pokemonevolution

import com.google.gson.annotations.SerializedName

data class EvolutionChainDto(
    val id: Int,
    val chain: EvolutionNodeDto
)

data class EvolutionNodeDto(
    val species: NamedResourceDto,
    @SerializedName("evolves_to")
    val evolvesTo: List<EvolutionNodeDto>
)