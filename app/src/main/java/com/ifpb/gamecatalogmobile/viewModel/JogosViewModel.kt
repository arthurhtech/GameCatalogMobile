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

enum class FiltroCatalogo(val label: String, val orderingParam: String?) {
    RELEVANTES("Relevantes atualmente", null),
    TOP_JOGOS("Top jogos", "-metacritic")
}

class JogosViewModel : ViewModel() {

    private val repository = JogosRepository()

    // Estados da tela Explorar (RAWG)
    private val _jogosPopulares = MutableStateFlow<List<JogoRawg>>(emptyList())
    val jogosPopulares: StateFlow<List<JogoRawg>> = _jogosPopulares.asStateFlow()

    private val _textoBusca = MutableStateFlow("")
    val textoBusca: StateFlow<String> = _textoBusca.asStateFlow()

    private val _filtroAtual = MutableStateFlow(FiltroCatalogo.RELEVANTES)
    val filtroAtual: StateFlow<FiltroCatalogo> = _filtroAtual.asStateFlow()

    // Estados da tela Favoritos (MockAPI)
    private val _minhaColecao = MutableStateFlow<List<JogoColecao>>(emptyList())
    val minhaColecao: StateFlow<List<JogoColecao>> = _minhaColecao.asStateFlow()

    // Estados de UI (Carregamento e Erro)
    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    private val _mensagemErro = MutableStateFlow<String?>(null)
    val mensagemErro: StateFlow<String?> = _mensagemErro.asStateFlow()

    init {
        carregarJogosPopulares()
        carregarMinhaColecao()
    }

    fun atualizarBusca(novoTexto: String) {
        _textoBusca.value = novoTexto
        carregarJogosPopulares()
    }

    fun selecionarFiltro(novoFiltro: FiltroCatalogo) {
        _filtroAtual.value = novoFiltro
        carregarJogosPopulares()
    }

    // RAWG (Carrega vitrine geral, busca ou filtro)
    fun carregarJogosPopulares() {
        viewModelScope.launch {
            _carregando.value = true
            _mensagemErro.value = null
            try {
                _jogosPopulares.value = repository.buscarJogos(
                    busca = _textoBusca.value,
                    ordenacao = _filtroAtual.value.orderingParam
                )
            } catch (e: Exception) {
                _mensagemErro.value = "Falha ao carregar jogos. Verifique sua conexão."
                e.printStackTrace()
            } finally {
                _carregando.value = false
            }
        }
    }

    // MockAPI (CRUD da coleção)
    fun carregarMinhaColecao() {
        viewModelScope.launch {
            try {
                _minhaColecao.value = repository.obterColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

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
                carregarMinhaColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun atualizarJogoColecao(
        jogo: JogoColecao,
        novoStatus: String,
        novaNota: Int = jogo.notaPessoal
    ) {
        if (jogo.id == null) return
        viewModelScope.launch {
            try {
                val jogoAtualizado = jogo.copy(status = novoStatus, notaPessoal = novaNota)
                repository.atualizarColecao(jogo.id, jogoAtualizado)
                carregarMinhaColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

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