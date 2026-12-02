package com.ifpb.gamecatalogmobile.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ifpb.gamecatalogmobile.data.model.JogoRawg
import com.ifpb.gamecatalogmobile.ui.components.GameCard
import com.ifpb.gamecatalogmobile.viewModel.FiltroCatalogo
import com.ifpb.gamecatalogmobile.viewModel.JogosViewModel

@Composable
fun TelaExplorar(
    viewModel: JogosViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colecao by viewModel.minhaColecao.collectAsState()
    val jogos by viewModel.jogosPopulares.collectAsState()
    val textoBusca by viewModel.textoBusca.collectAsState()
    val filtroAtual by viewModel.filtroAtual.collectAsState()
    val carregando by viewModel.carregando.collectAsState()
    val carregandoMais by viewModel.carregandoMais.collectAsState()
    val mensagemErro by viewModel.mensagemErro.collectAsState()

    var jogoSelecionado by remember { mutableStateOf<JogoRawg?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "PlayDex",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        OutlinedTextField(
            value = textoBusca,
            onValueChange = { viewModel.atualizarBusca(it) },
            placeholder = { Text("Buscar jogo...") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            trailingIcon = {
                if (textoBusca.isNotEmpty()) {
                    IconButton(onClick = { viewModel.atualizarBusca("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FiltroCatalogo.entries.forEach { filtro ->
                FilterChip(
                    selected = filtroAtual == filtro,
                    onClick = { viewModel.selecionarFiltro(filtro) },
                    label = { Text(filtro.label) }
                )
            }
        }

        when {
            carregando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            mensagemErro != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(mensagemErro ?: "")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.carregarJogosPopulares() }) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }
            jogos.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nenhum jogo encontrado.")
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(jogos, key = { it.id }) { jogo ->
                        GameCard(
                            jogo = jogo,
                            onClick = { jogoSelecionado = jogo }
                        )
                    }

                    item {
                        LaunchedEffect(jogos.size) {
                            viewModel.carregarMaisJogos()
                        }

                        if (carregandoMais) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    jogoSelecionado?.let { jogo ->
        val jaFavoritado = colecao.any { it.titulo.equals(jogo.titulo, ignoreCase = true) }

        AlertDialog(
            onDismissRequest = { jogoSelecionado = null },
            title = { Text(text = jogo.titulo, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (jogo.nota > 0.0) {
                        Text("Nota RAWG: ★ ${jogo.nota}")
                    }
                    if ((jogo.metacritic ?: 0) > 0) {
                        Text("Metacritic: ${jogo.metacritic}")
                    }
                    Text("Lançamento: ${jogo.dataLancamento ?: "Não informado"}")
                    Text("Gêneros: ${jogo.generosFormatados()}")
                    Text("Plataformas: ${jogo.plataformasFormatadas()}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adicionarAosFavoritos(jogo) { mensagem ->
                            Toast.makeText(context, mensagem, Toast.LENGTH_SHORT).show()
                        }
                        jogoSelecionado = null
                    },
                    enabled = !jaFavoritado
                ) {
                    Text(if (jaFavoritado) "Já na Estante" else "Favoritar")
                }
            },
            dismissButton = {
                TextButton(onClick = { jogoSelecionado = null }) {
                    Text("Fechar")
                }
            }
        )
    }
}