package com.ifpb.gamecatalogmobile.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.data.model.JogoRawg
import com.ifpb.gamecatalogmobile.data.repository.JogosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JogosViewModel : ViewModel() {

    private val repository = JogosRepository()

    // Estados para a tela de Explore (RAWG)
    private val _jogosPopulares = MutableStateFlow<List<JogoRawg>>(emptyList())
    val jogosPopulares: StateFlow<List<JogoRawg>> = _jogosPopulares.asStateFlow()

    // Estados para a tela de Coleção (MockAPI)
    private val _minhaColecao = MutableStateFlow<List<JogoColecao>>(emptyList())
    val minhaColecao: StateFlow<List<JogoColecao>> = _minhaColecao.asStateFlow()

    // Estado para controlar se está carregando dados da rede
    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    init {
        carregarJogosPopulares()
        carregarMinhaColecao()
    }

    // 1. GET - RAWG
    fun carregarJogosPopulares() {
        viewModelScope.launch {
            _carregando.value = true
            try {
                _jogosPopulares.value = repository.obterJogosPopulares()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _carregando.value = false
            }
        }
    }

    // 2. GET - MockAPI
    fun carregarMinhaColecao() {
        viewModelScope.launch {
            try {
                _minhaColecao.value = repository.obterColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 3. POST - Salva um jogo da RAWG na sua coleção do MockAPI
    fun adicionarAosFavoritos(jogoRawg: JogoRawg) {
        viewModelScope.launch {
            try {
                val novoJogo = JogoColecao(
                    titulo = jogoRawg.titulo,
                    capaUrl = jogoRawg.capaUrl ?: "",
                    status = "Quero Jogar",
                    notaPessoal = 5
                )
                repository.adicionarColecao(novoJogo)
                carregarMinhaColecao() // Atualiza a lista local
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 4. PUT - Atualiza o status/nota de um jogo na nuvem
    fun atualizarJogoColecao(jogo: JogoColecao, novoStatus: String) {
        if (jogo.id == null) return
        viewModelScope.launch {
            try {
                val jogoAtualizado = jogo.copy(status = novoStatus)
                repository.atualizarColecao(jogo.id, jogoAtualizado)
                carregarMinhaColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 5. DELETE - Remove um jogo da nuvem
    fun removerDaColecao(id: String) {
        viewModelScope.launch {
            try {
                repository.removerColecao(id)
                carregarMinhaColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}