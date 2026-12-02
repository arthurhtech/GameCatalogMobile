package com.ifpb.gamecatalogmobile.data.model

data class JogoColecao(
    val id: String? = null,
    val titulo: String,
    val capaUrl: String,
    val status: String,
    val notaPessoal: Int = 5,  // De 1 a 5 estrelas
    val anotacao: String = ""
)