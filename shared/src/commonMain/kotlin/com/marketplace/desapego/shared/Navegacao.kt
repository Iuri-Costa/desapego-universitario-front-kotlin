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
    OPERACOES;

    val titulo: String
        get() = when (this) {
            LANDING -> "Início"
            ANUNCIOS -> "Anúncios"
            DETALHE -> "Detalhe do anúncio"
            ENTRAR -> "Entrar"
            CRIAR_CONTA -> "Criar conta"
            ANUNCIAR -> "Anunciar item"
            VERIFICAR_EMAIL -> "Verificar e-mail"
            RECUPERAR_SENHA -> "Recuperar senha"
            PERFIL -> "Perfil"
            FAVORITOS -> "Favoritos"
            MENSAGENS -> "Mensagens"
            CONVERSA -> "Conversa"
            RESERVAS -> "Reservas"
            NOTIFICACOES -> "Avisos"
            DENUNCIAS -> "Denúncias"
            ADMIN -> "Administração"
            AVALIACOES -> "Avaliações"
            IMAGENS -> "Imagens"
            ESTADOS -> "Estados da interface"
            STATUS -> "Estado da API"
            OPERACOES -> "Console"
        }

    val destinoRaiz: Tela
        get() = when (this) {
            DETALHE -> ANUNCIOS
            CONVERSA -> MENSAGENS
            ENTRAR, CRIAR_CONTA, VERIFICAR_EMAIL, RECUPERAR_SENHA, ESTADOS -> LANDING
            ANUNCIAR, AVALIACOES, IMAGENS -> PERFIL
            FAVORITOS, NOTIFICACOES, DENUNCIAS, ADMIN, STATUS, OPERACOES -> PERFIL
            else -> this
        }

    val destinoTopLevel: Boolean
        get() = this in TOP_LEVEL

    companion object {
        val TOP_LEVEL = setOf(LANDING, ANUNCIOS, MENSAGENS, RESERVAS, PERFIL)
        val EXTRAS = listOf(
            FAVORITOS, NOTIFICACOES, DENUNCIAS, ADMIN, AVALIACOES,
            IMAGENS, ESTADOS, STATUS, OPERACOES,
        )
    }
}

class Navegador {
    private val pilha = mutableStateListOf(Tela.LANDING)

    val atual: Tela get() = pilha.last()
    val anterior: Tela? get() = pilha.getOrNull(pilha.lastIndex - 1)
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
