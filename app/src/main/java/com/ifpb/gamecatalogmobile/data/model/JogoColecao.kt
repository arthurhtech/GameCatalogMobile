package com.ifpb.gamecatalogmobile.data.model

data class JogoColecao(
    val id: String? = null,
    val titulo: String,
    val capaUrl: String,
    val status: String,
    val notaPessoal: Int = 0, // 0 a 5
    val anotacao: String? = ""
)