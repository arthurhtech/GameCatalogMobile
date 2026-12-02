package com.ifpb.gamecatalogmobile.data.repository

import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.data.model.JogoRawg
import com.ifpb.gamecatalogmobile.data.network.RetrofitClient

class JogosRepository {

    private val rawgApiKey = "99b265750bec4878a9271911680f13e4"


    suspend fun buscarJogos(busca: String? = null, ordenacao: String? = null, pagina: Int = 1): List<JogoRawg> {
        val resposta = RetrofitClient.rawgService.buscarJogos(
            apiKey = rawgApiKey,
            busca = busca?.takeIf { it.isNotBlank() },
            ordenacao = ordenacao,
            pagina = pagina
        )
        return resposta.results
    }

    suspend fun obterColecao(): List<JogoColecao> {
        return RetrofitClient.mockApiService.obterMinhaColecao()
    }

    suspend fun adicionarColecao(jogo: JogoColecao): JogoColecao {
        return RetrofitClient.mockApiService.adicionarAosFavoritos(jogo)
    }

    suspend fun atualizarColecao(id: String, jogo: JogoColecao): JogoColecao {
        return RetrofitClient.mockApiService.atualizarJogo(id, jogo)
    }

    suspend fun removerColecao(id: String) {
        RetrofitClient.mockApiService.removerDaColecao(id)
    }
}