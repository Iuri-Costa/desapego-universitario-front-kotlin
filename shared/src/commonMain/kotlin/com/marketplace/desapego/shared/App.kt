package com.marketplace.desapego.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
        aoMudarSessao = { versaoSessao++ },
        aoAtualizarResumo = { versaoResumo++ },
    )

    Scaffold(
        containerColor = Papel.fundo,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(Papel.papelao),
                content = {},
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(Papel.papelao)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                if (navegador.podeVoltar) {
                    PapelChip("← Voltar", false) { navegador.voltar() }
                }
                PapelChip("Início", navegador.atual == Tela.LANDING) { navegador.abrir(Tela.LANDING) }
                PapelChip("Anúncios", abaAtiva(navegador.atual, Tela.ANUNCIOS)) { navegador.abrir(Tela.ANUNCIOS) }
                PapelChip("Anunciar", navegador.atual == Tela.ANUNCIAR) { navegador.abrir(Tela.ANUNCIAR) }
                PapelChip("Mensagens", abaAtiva(navegador.atual, Tela.MENSAGENS)) { navegador.abrir(Tela.MENSAGENS) }
                PapelChip("Reservas", navegador.atual == Tela.RESERVAS) { navegador.abrir(Tela.RESERVAS) }
                PapelChip("Perfil", navegador.atual == Tela.PERFIL) { navegador.abrir(Tela.PERFIL) }
                PapelChip("Status", navegador.atual == Tela.STATUS) { navegador.abrir(Tela.STATUS) }
                PapelChip("Console", navegador.atual == Tela.OPERACOES) { navegador.abrir(Tela.OPERACOES) }
            }
        },
    ) { preenchimento ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimento),
        ) {
            AnimatedContent(
                targetState = navegador.atual,
                transitionSpec = {
                    val avancando = targetState.ordinal >= initialState.ordinal
                    (fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                        animationSpec = tween(220),
                        initialOffsetX = { largura -> if (avancando) largura / 10 else -largura / 10 },
                    )) togetherWith (fadeOut(animationSpec = tween(150)) + slideOutHorizontally(
                        animationSpec = tween(150),
                        targetOffsetX = { largura -> if (avancando) -largura / 12 else largura / 12 },
                    ))
                },
                label = "transicao-tela",
            ) { tela ->
                Conteudo(ambiente, tela)
            }
        }
    }
}

private fun abaAtiva(tela: Tela, aba: Tela): Boolean = when (aba) {
    Tela.ANUNCIOS -> tela == Tela.ANUNCIOS || tela == Tela.DETALHE
    Tela.MENSAGENS -> tela == Tela.MENSAGENS || tela == Tela.CONVERSA
    else -> tela == aba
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
