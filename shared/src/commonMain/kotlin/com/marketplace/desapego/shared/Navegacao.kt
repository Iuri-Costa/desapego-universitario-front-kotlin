package com.marketplace.desapego.shared

import androidx.compose.runtime.mutableStateListOf

enum class Tela {
    LANDING,
    ANUNCIOS,
    DETALHE,
    ENTRAR,
    CRIAR_CONTA,
    ANUNCIAR,
    VERIFICAR_EMAIL,
    RECUPERAR_SENHA,
    PERFIL,
    FAVORITOS,
    MENSAGENS,
    CONVERSA,
    RESERVAS,
    NOTIFICACOES,
    DENUNCIAS,
    ADMIN,
    AVALIACOES,
    IMAGENS,
    ESTADOS,
    STATUS,
    OPERACOES,
}

class Navegador {
    private val pilha = mutableStateListOf(Tela.LANDING)

    val atual: Tela get() = pilha.last()
    val podeVoltar: Boolean get() = pilha.size > 1

    fun ir(tela: Tela) {
        if (tela != atual) pilha.add(tela)
    }

    fun trocar(tela: Tela) {
        if (podeVoltar) pilha[pilha.lastIndex] = tela else pilha.add(tela)
    }

    fun voltar() {
        if (podeVoltar) pilha.removeAt(pilha.lastIndex)
    }

    fun reiniciar(tela: Tela = Tela.LANDING) {
        pilha.clear()
        pilha.add(tela)
    }
}
