package com.example.pokemonevolution

import com.google.gson.annotations.SerializedName

data class PokemonDto(
    val id: Int,
    val name: String,
    val sprites: PokemonSpritesDto,
    val types: List<PokemonTypeDto>,
    val stats: List<PokemonStatDto>,
    val species: NamedResourceDto
)

data class PokemonSpritesDto(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonTypeDto(
    val type: NamedResourceDto
)

data class PokemonStatDto(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: NamedResourceDto
)