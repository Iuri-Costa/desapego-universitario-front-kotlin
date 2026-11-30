package com.marketplace.desapego.shared

data class Ambiente(
    val api: Api,
    val navegador: Navegador,
    val logado: Boolean,
    val nomeUsuario: String,
    val anuncioId: String,
    val usuarioId: String,
    val aoSelecionarAnuncio: (String) -> Unit,
    val aoSelecionarUsuario: (String) -> Unit,
    val aoMudarSessao: () -> Unit,
    val aoAtualizarResumo: () -> Unit,
)
