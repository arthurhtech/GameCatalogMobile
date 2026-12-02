package com.ifpb.gamecatalogmobile.data.repository

import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.data.model.JogoRawg
import com.ifpb.gamecatalogmobile.data.network.RetrofitClient

class JogosRepository {

    // Cole a sua chave de API da RAWG aqui (grátis em rawg.io/apidocs)
    private val rawgApiKey = "99b265750bec4878a9271911680f13e4"

    // GET (RAWG) - Busca vitrine pública

    suspend fun buscarJogos(busca: String? = null, ordenacao: String? = null, pagina: Int = 1): List<JogoRawg> {
        val resposta = RetrofitClient.rawgService.buscarJogos(
            apiKey = rawgApiKey,
            busca = busca?.takeIf { it.isNotBlank() },
            ordenacao = ordenacao,
            pagina = pagina
        )
        return resposta.results
    }

    // GET (MockAPI) - Busca sua coleção na nuvem
    suspend fun obterColecao(): List<JogoColecao> {
        return RetrofitClient.mockApiService.obterMinhaColecao()
    }

    // POST (MockAPI) - Salva novo jogo na nuvem
    suspend fun adicionarColecao(jogo: JogoColecao): JogoColecao {
        return RetrofitClient.mockApiService.adicionarAosFavoritos(jogo)
    }

    // PUT (MockAPI) - Atualiza status ou nota do jogo
    suspend fun atualizarColecao(id: String, jogo: JogoColecao): JogoColecao {
        return RetrofitClient.mockApiService.atualizarJogo(id, jogo)
    }

    // DELETE (MockAPI) - Apaga jogo da nuvem
    suspend fun removerColecao(id: String) {
        RetrofitClient.mockApiService.removerDaColecao(id)
    }
}