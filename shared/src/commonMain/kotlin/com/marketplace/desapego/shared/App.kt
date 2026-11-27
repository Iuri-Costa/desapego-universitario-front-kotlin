package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@OptIn(ExperimentalMaterial3Api::class)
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

    val resumoToken = remember(versaoSessao, versaoResumo) { api.tokenResumo }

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
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Desapego Universitário",
                            color = Papel.tinta,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "v$appVersion · API ${ApiConfig.API_VERSION} · ${platformName()}",
                            color = Papel.suave,
                            fontSize = 11.sp,
                        )
                    }
                },
                actions = {
                    if (navegador.podeVoltar) {
                        TextButton(onClick = { navegador.voltar() }) {
                            Text("Voltar", color = Papel.tinta, fontSize = 13.sp)
                        }
                    }
                    if (logado) {
                        TextButton(onClick = { navegador.reiniciar(Tela.PERFIL) }) {
                            Text(nomeUsuario, color = Papel.tinta, fontSize = 13.sp)
                        }
                    }
                },
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(Papel.cartao)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                PapelChip("Início", navegador.atual == Tela.LANDING) { navegador.reiniciar(Tela.LANDING) }
                PapelChip("Anúncios", navegador.atual == Tela.ANUNCIOS) { navegador.reiniciar(Tela.ANUNCIOS) }
                PapelChip("Anunciar", navegador.atual == Tela.ANUNCIAR) { navegador.reiniciar(Tela.ANUNCIAR) }
                PapelChip("Mensagens", navegador.atual == Tela.MENSAGENS) { navegador.reiniciar(Tela.MENSAGENS) }
                PapelChip("Reservas", navegador.atual == Tela.RESERVAS) { navegador.reiniciar(Tela.RESERVAS) }
                PapelChip("Perfil", navegador.atual == Tela.PERFIL) { navegador.reiniciar(Tela.PERFIL) }
                PapelChip("Status", navegador.atual == Tela.STATUS) { navegador.reiniciar(Tela.STATUS) }
                PapelChip("Console", navegador.atual == Tela.OPERACOES) { navegador.reiniciar(Tela.OPERACOES) }
            }
        },
    ) { preenchimento ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(preenchimento),
        ) {
            Text(
                if (logado) "Sessão ativa · $resumoToken" else "Sessão não autenticada",
                color = Papel.suave,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
            )
            Conteudo(ambiente)
        }
    }
}

@Composable
private fun Conteudo(amb: Ambiente) {
    val tela = amb.navegador.atual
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
            Text(
                "Entre na sua conta para continuar. Esta área reúne anúncios, mensagens, reservas e configurações do seu perfil.",
                color = Papel.tinta,
                fontSize = 14.sp,
            )
            PapelBotao("Entrar", aoClicar = { amb.navegador.ir(Tela.ENTRAR) }, destaque = true)
            PapelBotao("Criar conta", aoClicar = { amb.navegador.ir(Tela.CRIAR_CONTA) })
            PapelBotao("Voltar aos anúncios", aoClicar = { amb.navegador.reiniciar(Tela.ANUNCIOS) })
        }
    }
}
