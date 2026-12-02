package com.ifpb.gamecatalogmobile.data.model

import com.google.gson.annotations.SerializedName

data class RawgResponse(
    val results: List<JogoRawg>
)

data class JogoRawg(
    val id: Int,
    @SerializedName("name") val titulo: String,
    @SerializedName("background_image") val capaUrl: String?,
    @SerializedName("rating") val nota: Double,
    @SerializedName("metacritic") val metacritic: Int? = null,
    @SerializedName("released") val dataLancamento: String?,
    @SerializedName("genres") val generos: List<GeneroDto>? = emptyList(),
    @SerializedName("platforms") val plataformas: List<PlataformaWrapper>? = emptyList()
) {
    fun generosFormatados(): String =
        generos?.joinToString(", ") { it.name }?.ifBlank { "Não informado" } ?: "Não informado"

    fun plataformasFormatadas(): String =
        plataformas?.joinToString(", ") { it.platform.name }?.ifBlank { "Não informado" } ?: "Não informado"
}

data class GeneroDto(val name: String)
data class PlataformaWrapper(val platform: PlataformaDto)
data class PlataformaDto(val name: String)