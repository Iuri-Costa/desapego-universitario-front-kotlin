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
    val tamanhoPilha: Int get() = pilha.size

    fun ir(tela: Tela) {
        if (tela == atual) return
        pilha.add(tela)
        while (pilha.size > LIMITE) pilha.removeAt(0)
    }

    fun abrir(tela: Tela) {
        val indice = pilha.lastIndexOf(tela)
        if (indice >= 0) {
            while (pilha.lastIndex > indice) pilha.removeAt(pilha.lastIndex)
        } else {
            ir(tela)
        }
    }

    fun trocar(tela: Tela) {
        if (podeVoltar) {
            pilha[pilha.lastIndex] = tela
        } else {
            ir(tela)
        }
    }

    fun voltar() {
        if (podeVoltar) pilha.removeAt(pilha.lastIndex)
    }

    fun voltarOuIr(tela: Tela) {
        if (podeVoltar) voltar() else reiniciar(tela)
    }

    fun reiniciar(tela: Tela = Tela.LANDING) {
        pilha.clear()
        pilha.add(tela)
    }

    private companion object {
        const val LIMITE = 12
    }
}
