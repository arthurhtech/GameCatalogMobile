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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

enum class FiltroCatalogo(val label: String, val orderingParam: String?) {
    RELEVANTES("Em Alta", null),
    TOP_JOGOS("Mais bem avaliados", "-metacritic")
}

class JogosViewModel : ViewModel() {

    private val repository = JogosRepository()

    private val _jogosPopulares = MutableStateFlow<List<JogoRawg>>(emptyList())
    val jogosPopulares: StateFlow<List<JogoRawg>> = _jogosPopulares.asStateFlow()

    private val _textoBusca = MutableStateFlow("")
    val textoBusca: StateFlow<String> = _textoBusca.asStateFlow()

    private val _filtroAtual = MutableStateFlow(FiltroCatalogo.RELEVANTES)
    val filtroAtual: StateFlow<FiltroCatalogo> = _filtroAtual.asStateFlow()

    private val _minhaColecao = MutableStateFlow<List<JogoColecao>>(emptyList())
    val minhaColecao: StateFlow<List<JogoColecao>> = _minhaColecao.asStateFlow()

    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando.asStateFlow()

    private val _carregandoMais = MutableStateFlow(false)
    val carregandoMais: StateFlow<Boolean> = _carregandoMais.asStateFlow()

    private val _mensagemErro = MutableStateFlow<String?>(null)
    val mensagemErro: StateFlow<String?> = _mensagemErro.asStateFlow()

    private var paginaAtual = 1
    private var fimDaLista = false
    private var buscaJob: Job? = null

    init {
        carregarJogosPopulares()
        carregarMinhaColecao()
    }

    fun atualizarBusca(novoTexto: String) {
        _textoBusca.value = novoTexto
        buscaJob?.cancel() // Esperar digitação acabar

        if (novoTexto.isBlank()) {
            carregarJogosPopulares() // Se vazio
            return
        }

        buscaJob = viewModelScope.launch {
            delay(500L.milliseconds)
            carregarJogosPopulares()
        }
    }

    fun selecionarFiltro(novoFiltro: FiltroCatalogo) {
        buscaJob?.cancel()
        _filtroAtual.value = novoFiltro
        carregarJogosPopulares()
    }

    // Primeiro GET
    fun carregarJogosPopulares() {
        paginaAtual = 1
        fimDaLista = false
        viewModelScope.launch {
            _carregando.value = true
            _mensagemErro.value = null
            try {
                val resultados = repository.buscarJogos(
                    busca = _textoBusca.value,
                    ordenacao = _filtroAtual.value.orderingParam,
                    pagina = 1
                )
                _jogosPopulares.value = resultados.distinctBy { it.id }
                fimDaLista = resultados.isEmpty()
            } catch (e: Exception) {
                _mensagemErro.value = "Falha ao carregar jogos. Verifique sua conexão."
                e.printStackTrace()
            } finally {
                _carregando.value = false
            }
        }
    }

    // Carrega mais com rolagem
    fun carregarMaisJogos() {
        if (_carregando.value || _carregandoMais.value || fimDaLista) return

        viewModelScope.launch {
            _carregandoMais.value = true
            val proximaPagina = paginaAtual + 1
            try {
                val novosJogos = repository.buscarJogos(
                    busca = _textoBusca.value,
                    ordenacao = _filtroAtual.value.orderingParam,
                    pagina = proximaPagina
                )
                if (novosJogos.isEmpty()) {
                    fimDaLista = true
                } else {
                    paginaAtual = proximaPagina
                    _jogosPopulares.value = (_jogosPopulares.value + novosJogos).distinctBy { it.id }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _carregandoMais.value = false
            }
        }
    }

    // CRUD Favoritos
    fun carregarMinhaColecao() {
        viewModelScope.launch {
            try {
                _minhaColecao.value = repository.obterColecao()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun adicionarAosFavoritos(
        jogoRawg: JogoRawg,
        nota: Int = 0,
        anotacao: String = "",
        onResultado: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val novoJogo = JogoColecao(
                    titulo = jogoRawg.titulo,
                    capaUrl = jogoRawg.capaUrl ?: "",
                    status = "Quero Jogar",
                    notaPessoal = nota.coerceIn(0, 5),
                    anotacao = anotacao
                )
                repository.adicionarColecao(novoJogo)
                carregarMinhaColecao()
                onResultado("Adicionado aos favoritos!")
            } catch (e: Exception) {
                e.printStackTrace()
                onResultado("Erro ao favoritar jogo.")
            }
        }
    }

    fun atualizarJogoColecao(
        jogo: JogoColecao,
        novaNota: Int,
        novaAnotacao: String,
        novoStatus: String,
        onResultado: (String) -> Unit = {}
    ) {
        if (jogo.id == null) return
        viewModelScope.launch {
            try {
                val jogoAtualizado = jogo.copy(
                    notaPessoal = novaNota.coerceIn(0, 5),
                    anotacao = novaAnotacao,
                    status = novoStatus
                )
                repository.atualizarColecao(jogo.id, jogoAtualizado)
                carregarMinhaColecao()
                onResultado("Alterações salvas!")
            } catch (e: Exception) {
                e.printStackTrace()
                onResultado("Erro ao atualizar jogo.")
            }
        }
    }

    fun removerDaColecao(
        id: String,
        onResultado: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.removerColecao(id)
                carregarMinhaColecao()
                onResultado("Jogo removido da estante.")
            } catch (e: Exception) {
                e.printStackTrace()
                onResultado("Erro ao remover jogo.")
            }
        }
    }
}