package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

/** Resolve URLs relativas devolvidas pelo storage local contra a base da API. */
fun urlImagemApi(url: String?): String? {
    val endereco = url?.trim()?.takeIf { it.isNotBlank() } ?: return null
    if (endereco.startsWith("http://", true) || endereco.startsWith("https://", true) || endereco.startsWith("data:", true)) {
        return endereco
    }
    if (!endereco.startsWith("/")) return endereco
    val base = (apiBaseUrlOverride() ?: ApiConfig.DEFAULT_BASE_URL).trim().trimEnd('/')
    return "$base$endereco"
}

/**
 * Foto do anúncio com fallback para o placeholder. [sobrepor] permite desenhar etiquetas
 * (categoria, capa etc.) em cima da imagem sem perder o enquadramento.
 */
@Composable
fun FotoAnuncio(
    url: String?,
    descricao: String,
    modifier: Modifier = Modifier,
    vazio: String = "Sem foto",
    forma: Shape = Formas.anuncio,
    espessuraBorda: Dp = 2.dp,
    sobrepor: @Composable BoxScope.() -> Unit = {},
) {
    val endereco = urlImagemApi(url)
    Box(
        modifier = modifier
            .clip(forma)
            .background(Papel.fotoFundo)
            .hachuraFoto()
            .border(espessuraBorda, Papel.tinta, forma),
        contentAlignment = Alignment.Center,
    ) {
        if (endereco != null) {
            AsyncImage(
                model = endereco,
                contentDescription = descricao,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                vazio,
                color = Papel.placeholder,
                fontFamily = Tipografia.mono,
                fontSize = 13.sp,
            )
        }
        sobrepor()
    }
}
