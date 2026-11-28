package com.marketplace.desapego.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TELAS_PUBLICAS = setOf(
    Tela.LANDING,
    Tela.ANUNCIOS,
    Tela.DETALHE,
    Tela.ENTRAR,
    Tela.CRIAR_CONTA,
    Tela.VERIFICAR_EMAIL,
    Tela.RECUPERAR_SENHA,
    Tela.ESTADOS,
    Tela.STATUS,
    Tela.OPERACOES,
)

private fun simbolo(tela: Tela): String = when (tela) {
    Tela.LANDING -> "⌂"
    Tela.ANUNCIOS -> "▤"
    Tela.MENSAGENS -> "✉"
    Tela.RESERVAS -> "▣"
    Tela.PERFIL -> "◉"
    else -> "•"
}

@Composable
fun App() {
    val api = remember { Api() }
    val navegador = remember { Navegador() }

    var logado by remember { mutableStateOf(api.logado) }
    var nomeUsuario by remember { mutableStateOf("") }
    var anuncioId by remember { mutableStateOf("") }
    var conversa by remember { mutableStateOf<ConversaDto?>(null) }
    var usuarioId by remember { mutableStateOf("") }
    var versaoSessao by remember { mutableIntStateOf(0) }
    var versaoResumo by remember { mutableIntStateOf(0) }
    var menuAberto by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { api.fechar() }
    }

    LaunchedEffect(versaoSessao) {
        logado = api.logado
        nomeUsuario = if (logado) {
            try {
                api.perfil().nome
            } catch (_: Exception) {
                "Usuário autenticado"
            }
        } else {
            ""
        }
    }

    val ambiente = Ambiente(
        api = api,
        navegador = navegador,
        logado = logado,
        nomeUsuario = nomeUsuario,
        anuncioId = anuncioId,
        conversa = conversa,
        usuarioId = usuarioId,
        aoSelecionarAnuncio = { anuncioId = it },
        aoSelecionarConversa = { conversa = it },
        aoSelecionarUsuario = { usuarioId = it },
        aoMudarSessao = {
            val agoraLogado = api.logado
            when {
                !logado && agoraLogado -> {
                    val anterior = navegador.anterior
                    val destino = if (anterior != null && anterior !in TELAS_PUBLICAS) anterior else Tela.PERFIL
                    navegador.reiniciar(destino)
                }
                logado && !agoraLogado -> navegador.reiniciar(Tela.LANDING)
            }
            versaoSessao++
        },
        aoAtualizarResumo = { versaoResumo++ },
    )

    val telaAtual = navegador.atual

    Scaffold(
        containerColor = Papel.fundo,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Papel.cartao),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!telaAtual.destinoTopLevel) {
                    TextButton(onClick = { navegador.voltarOuIr(telaAtual.destinoRaiz) }) {
                        Text("←", color = Papel.tinta, fontSize = 18.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.padding(start = 12.dp))
                }
                Text(
                    telaAtual.titulo,
                    color = Papel.tinta,
                    fontFamily = Tipografia.mao,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = { menuAberto = true }) {
                    Text("⋯", color = Papel.tinta, fontSize = 20.sp)
                }
                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = { menuAberto = false },
                ) {
                    Tela.EXTRAS.forEach { opcao ->
                        DropdownMenuItem(
                            text = { Text(opcao.titulo, fontSize = 14.sp) },
                            onClick = {
                                navegador.abrir(opcao)
                                menuAberto = false
                            },
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (telaAtual.destinoTopLevel) {
                NavigationBar(containerColor = Papel.cartao) {
                    Tela.TOP_LEVEL.forEach { destino ->
                        NavigationBarItem(
                            selected = telaAtual == destino,
                            onClick = { navegador.abrir(destino) },
                            icon = { Text(simbolo(destino), fontSize = 18.sp) },
                            label = { Text(destino.titulo, fontSize = 11.sp) },
                        )
                    }
                }
            }
        },
    ) { preenchimento ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimento),
        ) {
            AnimatedContent(
                targetState = telaAtual,
                transitionSpec = {
                    val avancando = targetState.ordinal >= initialState.ordinal
                    (fadeIn(animationSpec = tween(200)) + slideInHorizontally(
                        animationSpec = tween(200),
                        initialOffsetX = { largura -> if (avancando) largura / 12 else -largura / 12 },
                    )) togetherWith (fadeOut(animationSpec = tween(120)) + slideOutHorizontally(
                        animationSpec = tween(120),
                        targetOffsetX = { largura -> if (avancando) -largura / 16 else largura / 16 },
                    ))
                },
                label = "transicao-tela",
            ) { tela ->
                Conteudo(ambiente, tela)
            }
        }
    }
}

@Composable
private fun Conteudo(amb: Ambiente, tela: Tela) {
    if (tela !in TELAS_PUBLICAS && !amb.logado) {
        TelaRequerLogin(amb)
        return
    }
    when (tela) {
        Tela.LANDING -> TelaLanding(amb)
        Tela.ANUNCIOS -> TelaAnuncios(amb)
        Tela.DETALHE -> TelaDetalheAnuncio(amb)
        Tela.ENTRAR -> TelaEntrar(amb)
        Tela.CRIAR_CONTA -> TelaCriarConta(amb)
        Tela.ANUNCIAR -> TelaAnunciar(amb)
        Tela.VERIFICAR_EMAIL -> TelaVerificarEmail(amb)
        Tela.RECUPERAR_SENHA -> TelaRecuperarSenha(amb)
        Tela.PERFIL -> TelaPerfil(amb)
        Tela.FAVORITOS -> TelaFavoritos(amb)
        Tela.MENSAGENS -> TelaMensagens(amb)
        Tela.CONVERSA -> TelaConversa(amb)
        Tela.RESERVAS -> TelaReservas(amb)
        Tela.NOTIFICACOES -> TelaNotificacoes(amb)
        Tela.DENUNCIAS -> TelaDenuncias(amb)
        Tela.ADMIN -> TelaAdmin(amb)
        Tela.AVALIACOES -> TelaAvaliacoes(amb)
        Tela.IMAGENS -> TelaImagens(amb)
        Tela.ESTADOS -> TelaEstados(amb)
        Tela.STATUS -> TelaStatus(amb)
        Tela.OPERACOES -> TelaOperacoes(amb)
    }
}

@Composable
private fun TelaRequerLogin(amb: Ambiente) {
    Column(
        modifier = Modifier.fillMaxSize().papelRulado().padding(20.dp),
    ) {
        PapelCartao {
            Etiqueta("Acesso protegido")
            TituloMao("Entre para continuar", 38.sp)
            Text(
                "Essa área reúne seus anúncios, mensagens e reservas.",
                color = Papel.textoSecundario,
                fontSize = 15.sp,
            )
            PapelBotao("Entrar", aoClicar = { amb.navegador.ir(Tela.ENTRAR) })
            PapelBotao("Criar conta", aoClicar = { amb.navegador.ir(Tela.CRIAR_CONTA) }, variante = VarianteBotao.TRANSPARENTE)
            PapelBotao("Voltar aos anúncios", aoClicar = { amb.navegador.abrir(Tela.ANUNCIOS) }, variante = VarianteBotao.ESCURO)
        }
    }
}
