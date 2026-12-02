package com.ifpb.gamecatalogmobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ifpb.gamecatalogmobile.ui.theme.LaranjaVibrante

@Composable
fun AvaliacaoEstrelas(
    nota: Int,
    onNotaChange: ((Int) -> Unit)? = null,
    tamanhoEstrela: Dp = 28.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        (1..5).forEach { estrela ->
            val preenchida = estrela <= nota
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Estrela $estrela",
                tint = if (preenchida) {
                    LaranjaVibrante
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                },
                modifier = Modifier
                    .size(tamanhoEstrela)
                    .then(
                        if (onNotaChange != null) {
                            Modifier.clickable {
                                onNotaChange(if (nota == estrela) 0 else estrela)
                            }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}