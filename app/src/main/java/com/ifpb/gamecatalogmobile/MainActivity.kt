package com.ifpb.gamecatalogmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ifpb.gamecatalogmobile.ui.TelaExplorar
import com.ifpb.gamecatalogmobile.ui.TelaFavoritos
import com.ifpb.gamecatalogmobile.ui.theme.AmareloSuave
import com.ifpb.gamecatalogmobile.ui.theme.GameCatalogMobileTheme
import com.ifpb.gamecatalogmobile.ui.theme.LaranjaVibrante
import com.ifpb.gamecatalogmobile.ui.theme.PretoCarvao
import com.ifpb.gamecatalogmobile.viewModel.JogosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameCatalogMobileTheme {
                val jogosViewModel: JogosViewModel = viewModel()
                var abaSelecionada by rememberSaveable { mutableIntStateOf(0) }

                // Atualiza a estante sempre que entrar na aba Favoritos
                LaunchedEffect(abaSelecionada) {
                    if (abaSelecionada == 1) {
                        jogosViewModel.carregarMinhaColecao()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = LaranjaVibrante,
                            contentColor = PretoCarvao
                        ) {
                            NavigationBarItem(
                                selected = abaSelecionada == 0,
                                onClick = { abaSelecionada = 0 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Explorar"
                                    )
                                },
                                label = { Text("Explorar") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PretoCarvao,
                                    selectedTextColor = PretoCarvao,
                                    indicatorColor = AmareloSuave,
                                    unselectedIconColor = PretoCarvao.copy(alpha = 0.7f),
                                    unselectedTextColor = PretoCarvao.copy(alpha = 0.7f)
                                )
                            )

                            NavigationBarItem(
                                selected = abaSelecionada == 1,
                                onClick = { abaSelecionada = 1 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Favoritos"
                                    )
                                },
                                label = { Text("Favoritos") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PretoCarvao,
                                    selectedTextColor = PretoCarvao,
                                    indicatorColor = AmareloSuave,
                                    unselectedIconColor = PretoCarvao.copy(alpha = 0.7f),
                                    unselectedTextColor = PretoCarvao.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    when (abaSelecionada) {
                        0 -> TelaExplorar(
                            viewModel = jogosViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        1 -> TelaFavoritos(
                            viewModel = jogosViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}