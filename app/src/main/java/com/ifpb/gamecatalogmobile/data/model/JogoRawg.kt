package com.ifpb.gamecatalogmobile.data.model

import com.google.gson.annotations.SerializedName

data class RawgResponse(
    val results: List<JogoRawg>
)

data class JogoRawg(
    val id: Int,
    @SerializedName("name") val titulo: String,
    @SerializedName("background_image") val capaUrl: String?,
    @SerializedName("rating") val nota: Double
)