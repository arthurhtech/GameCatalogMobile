package com.ifpb.gamecatalogmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ifpb.gamecatalogmobile.data.model.JogoColecao
import com.ifpb.gamecatalogmobile.ui.components.AvaliacaoEstrelas
import com.ifpb.gamecatalogmobile.ui.components.FavoritoCard
import com.ifpb.gamecatalogmobile.viewModel.JogosViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun TelaFavoritos(
    viewModel: JogosViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colecao by viewModel.minhaColecao.collectAsState()
    var jogoEmEdicao by remember { mutableStateOf<JogoColecao?>(null) }

    val opcoesStatus = listOf("Quero Jogar", "Jogando", "Zerado")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Minha Biblioteca",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = { viewModel.carregarMinhaColecao() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Atualizar estante")
            }
        }

        if (colecao.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sua estante está vazia.\nFavorite jogos na aba Explorar!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = colecao,
                    key = { it.id ?: "${it.titulo}_${it.hashCode()}" }
                ) { jogo ->
                    FavoritoCard(
                        jogo = jogo,
                        onClick = { jogoEmEdicao = jogo }
                    )
                }
            }
        }
    }

    // Pop-up
    jogoEmEdicao?.let { jogo ->
        var statusSelecionado by remember(jogo) { mutableStateOf(jogo.status) }
        var notaSelecionada by remember(jogo) { mutableIntStateOf(jogo.notaPessoal.coerceIn(0, 5)) }
        var anotacaoTexto by remember(jogo) { mutableStateOf(jogo.anotacao.orEmpty()) }

        AlertDialog(
            onDismissRequest = { jogoEmEdicao = null },
            title = {
                Text(
                    text = jogo.titulo,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Status:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        opcoesStatus.forEach { status ->
                            FilterChip(
                                selected = statusSelecionado == status,
                                onClick = { statusSelecionado = status },
                                label = { Text(status) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Text(
                        text = "Sua nota ($notaSelecionada/5):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    AvaliacaoEstrelas(
                        nota = notaSelecionada,
                        onNotaChange = { notaSelecionada = it },
                        tamanhoEstrela = 32.dp
                    )

                    OutlinedTextField(
                        value = anotacaoTexto,
                        onValueChange = { anotacaoTexto = it },
                        label = { Text("Anotação") },
                        placeholder = { Text("Ex: Jogar no modo difícil...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.atualizarJogoColecao(
                        jogo = jogo,
                        novaNota = notaSelecionada,
                        novaAnotacao = anotacaoTexto,
                        novoStatus = statusSelecionado
                    ) { mensagem ->
                        Toast.makeText(context, mensagem, Toast.LENGTH_SHORT).show()
                    }
                    jogoEmEdicao = null
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        jogo.id?.let { id ->
                            viewModel.removerDaColecao(id) { mensagem ->
                                Toast.makeText(context, mensagem, Toast.LENGTH_SHORT).show()
                            }
                        }
                        jogoEmEdicao = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remover",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Excluir")
                }
            }
        )
    }
}