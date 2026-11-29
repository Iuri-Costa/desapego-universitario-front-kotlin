package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private enum class EtapaVerificacao { AGUARDANDO, VERIFICADO, EXPIRADO }

private enum class EtapaRecuperacao { PEDIR, ENVIADO, REDEFINIR }

@Composable
fun TelaEntrar(amb: Ambiente) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf("") }
    var mostrarRenovacao by remember { mutableStateOf(false) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CabecalhoAuth()
        }

        item {
            CartaoComTapa(460.dp) {
                Etiqueta("Já possui conta?")
                MarcaTexto("Entrar", "Entrar", 38.sp)
                Text(
                    "Para anunciar itens e negociar com interessados",
                    color = Papel.textoSecundario,
                    fontSize = 14.sp,
                )
                CampoTexto("E-mail", email, placeholder = "nome.sobrenome@unifor.br") { email = it }
                CampoTexto("Senha", senha, secreto = true, placeholder = "••••••••") { senha = it }
                erro?.let { CaixaErroAuth(it) }
                PapelBotao(
                    if (ocupado) "Entrando..." else "Entrar",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escopo.launch {
                            ocupado = true
                            erro = null
                            mensagem = null
                            try {
                                val resposta = amb.api.login(email, senha)
                                mensagem = "Sessão iniciada. Tipo de acesso: ${resposta.tipo}."
                                amb.aoMudarSessao()
                            } catch (_: Exception) {
                                erro = "E-mail ou senha incorretos."
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    habilitado = !ocupado && email.isNotBlank() && senha.isNotBlank(),
                    variante = VarianteBotao.ACENTO,
                )
                if (googleClientId().isNotBlank()) {
                    PapelBotao(
                        if (ocupado) "Conectando ao Google..." else "Entrar com Google",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = {
                            escopo.launch {
                                ocupado = true
                                erro = null
                                mensagem = null
                                try {
                                    val idToken = entrarComGoogle()
                                    if (idToken == null) {
                                        erro = "Login com Google cancelado ou indisponível."
                                    } else {
                                        val resposta = amb.api.loginGoogle(idToken)
                                        mensagem = "Sessão iniciada com Google. Tipo de acesso: ${resposta.tipo}."
                                        amb.aoMudarSessao()
                                    }
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível entrar com Google."
                                } finally {
                                    ocupado = false
                                }
                            }
                        },
                        habilitado = !ocupado,
                        variante = VarianteBotao.TRANSPARENTE,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Ainda não possui conta?", color = Papel.textoSecundario, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(0.dp).padding(start = 6.dp))
                    LinkAuth("Cadastre-se aqui") { amb.navegador.ir(Tela.CRIAR_CONTA) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                ) {
                    LinkSecundario("Esqueci minha senha") { amb.navegador.ir(Tela.RECUPERAR_SENHA) }
                    LinkSecundario("Renovar acesso") { mostrarRenovacao = !mostrarRenovacao }
                }
                if (mostrarRenovacao) {
                    CampoTexto("Refresh token", refresh, placeholder = "Refresh token") { refresh = it }
                    PapelBotao(
                        "Renovar acesso",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = {
                            escopo.launch {
                                erro = null
                                mensagem = null
                                try {
                                    val resposta = amb.api.refresh(refresh)
                                    mensagem = "Acesso renovado. Tipo de acesso: ${resposta.tipo}."
                                    amb.aoMudarSessao()
                                    } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível renovar o acesso."
                                }
                            }
                        },
                        habilitado = refresh.isNotBlank(),
                        variante = VarianteBotao.TRANSPARENTE,
                    )
                }
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
fun TelaCriarConta(amb: Ambiente) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CabecalhoAuth()
        }

        item {
            CartaoComTapa(460.dp, Papel.branco) {
                Etiqueta("Primeiro acesso")
                MarcaTexto("Criar conta", "Criar conta", 38.sp)
                Text(
                    "Essas informações são necessárias para começar a anunciar",
                    color = Papel.textoSecundario,
                    fontSize = 14.sp,
                )
                CampoTexto("Nome", nome, placeholder = "Seu nome") { nome = it }
                CampoTexto("E-mail", email, placeholder = "nome.sobrenome@unifor.br") { email = it }
                CampoTexto("Senha", senha, secreto = true, placeholder = "••••••••") { senha = it }
                erro?.let { CaixaErroAuth(it) }
                PapelBotao(
                    if (ocupado) "Criando conta..." else "Criar conta",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escopo.launch {
                            ocupado = true
                            erro = null
                            try {
                                amb.api.cadastro(nome, email, senha)
                                amb.navegador.ir(Tela.VERIFICAR_EMAIL)
                            } catch (_: Exception) {
                                erro = "Este e-mail já está cadastrado."
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    habilitado = !ocupado && nome.isNotBlank() && email.isNotBlank() && senha.isNotBlank(),
                    variante = VarianteBotao.ACENTO,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Já possui conta?", color = Papel.textoSecundario, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(0.dp).padding(start = 6.dp))
                    LinkAuth("Acesse aqui") { amb.navegador.ir(Tela.ENTRAR) }
                }
            }
        }
    }
}

@Composable
fun TelaVerificarEmail(amb: Ambiente) {
    var etapa by remember { mutableStateOf(EtapaVerificacao.AGUARDANDO) }
    var token by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    fun reenviar() {
        escopo.launch {
            mensagem = null
            try {
                amb.api.reenviarVerificacao(email)
                etapa = EtapaVerificacao.AGUARDANDO
                mensagem = "Link reenviado. Verifique sua caixa de entrada."
            } catch (e: Exception) {
                mensagem = e.message ?: "Não foi possível reenviar o e-mail."
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { CabecalhoAuth() }

        item {
            CartaoComTapa(480.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (etapa) {
                        EtapaVerificacao.AGUARDANDO -> {
                            Etiqueta("Verificação de e-mail")
                            TituloMao("Confirme seu e-mail", 38.sp)
                            Text(
                                "Enviamos um link para",
                                color = Papel.textoSecundario,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                            )
                            CaixaTracejada(email.ifBlank { "nome.sobrenome@unifor.br" })
                            Text(
                                "Acesse seu e-mail e clique no link para ativar a conta.",
                                color = Papel.textoSecundario,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                            )
                            CampoTexto("Token recebido por e-mail", token, placeholder = "Token") { token = it }
                            PapelBotao(
                                "Reenviar e-mail",
                                modifier = Modifier.fillMaxWidth(),
                                aoClicar = { reenviar() },
                                variante = VarianteBotao.ACENTO,
                            )
                            PapelBotao(
                                "E-mail confirmado. Entrar",
                                modifier = Modifier.fillMaxWidth(),
                                aoClicar = {
                                    escopo.launch {
                                        mensagem = null
                                        try {
                                            amb.api.verificarEmail(token)
                                            etapa = EtapaVerificacao.VERIFICADO
                                        } catch (_: Exception) {
                                            etapa = EtapaVerificacao.EXPIRADO
                                        }
                                    }
                                },
                                variante = VarianteBotao.TRANSPARENTE,
                            )
                        }

                        EtapaVerificacao.VERIFICADO -> {
                            Etiqueta("Confirmação concluída")
                            TituloMao("E-mail confirmado", 38.sp)
                            Text(
                                "Acesse sua conta para começar a anunciar.",
                                color = Papel.textoSecundario,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                            )
                            PapelBotao(
                                "Entrar",
                                modifier = Modifier.fillMaxWidth(),
                                aoClicar = { amb.navegador.ir(Tela.ENTRAR) },
                                variante = VarianteBotao.ACENTO,
                            )
                        }

                        EtapaVerificacao.EXPIRADO -> {
                            Etiqueta("Link inválido", cor = Papel.erro)
                            TituloMao("Este link não é mais válido", 38.sp)
                            Text(
                                "Ele pode ter expirado ou já ter sido utilizado. Solicite um novo link e conclua a confirmação.",
                                color = Papel.textoSecundario,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                            )
                            PapelBotao(
                                "Reenviar e-mail",
                                modifier = Modifier.fillMaxWidth(),
                                aoClicar = { reenviar() },
                                variante = VarianteBotao.ACENTO,
                            )
                        }
                    }
                    mensagem?.let {
                        Text(it, color = Papel.destaque, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun TelaRecuperarSenha(amb: Ambiente) {
    var etapa by remember { mutableStateOf(EtapaRecuperacao.PEDIR) }
    var email by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { CabecalhoAuth() }

        item {
            CartaoComTapa(460.dp) {
                when (etapa) {
                    EtapaRecuperacao.PEDIR -> {
                        Etiqueta("Recuperação de senha")
                        MarcaTexto("Recuperar", "Recuperar", 38.sp)
                        Text(
                            "Informe seu e-mail para receber um link de redefinição de senha",
                            color = Papel.textoSecundario,
                            fontSize = 14.sp,
                        )
                        CampoTexto("E-mail", email, placeholder = "nome.sobrenome@unifor.br") { email = it }
                        erro?.let { CaixaErroAuth(it) }
                        PapelBotao(
                            if (ocupado) "Enviando..." else "Enviar link",
                            modifier = Modifier.fillMaxWidth(),
                            aoClicar = {
                                escopo.launch {
                                    ocupado = true
                                    erro = null
                                    try {
                                        amb.api.recuperarSenha(email)
                                        etapa = EtapaRecuperacao.ENVIADO
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível enviar o link."
                                    } finally {
                                        ocupado = false
                                    }
                                }
                            },
                            habilitado = !ocupado && email.isNotBlank(),
                            variante = VarianteBotao.ACENTO,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Lembrou da senha?", color = Papel.textoSecundario, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(0.dp).padding(start = 6.dp))
                            LinkAuth("Acesse aqui") { amb.navegador.ir(Tela.ENTRAR) }
                        }
                    }

                    EtapaRecuperacao.ENVIADO -> {
                        TituloMao("Verifique seu e-mail", 38.sp)
                        Text(
                            "Se houver conta associada a este e-mail, o link foi enviado. O recebimento pode levar alguns minutos.",
                            color = Papel.textoSecundario,
                            fontSize = 15.sp,
                        )
                        PapelBotao(
                            "Voltar para o login",
                            modifier = Modifier.fillMaxWidth(),
                            aoClicar = { amb.navegador.ir(Tela.ENTRAR) },
                            variante = VarianteBotao.TRANSPARENTE,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            LinkSecundario("Já recebi o link") { etapa = EtapaRecuperacao.REDEFINIR }
                        }
                    }

                    EtapaRecuperacao.REDEFINIR -> {
                        Etiqueta("Link validado")
                        MarcaTexto("Nova senha", "Nova senha", 38.sp)
                        Text(
                            "Defina uma senha forte para proteger sua conta",
                            color = Papel.textoSecundario,
                            fontSize = 14.sp,
                        )
                        CampoTexto("Nova senha", novaSenha, secreto = true, placeholder = "••••••••") { novaSenha = it }
                        CampoTexto("Token recebido por e-mail", token, placeholder = "Token") { token = it }
                        CaixaChecklist()
                        erro?.let { CaixaErroAuth(it) }
                        PapelBotao(
                            if (ocupado) "Salvando..." else "Salvar nova senha",
                            modifier = Modifier.fillMaxWidth(),
                            aoClicar = {
                                escopo.launch {
                                    ocupado = true
                                    erro = null
                                    try {
                                        amb.api.redefinirSenha(token, novaSenha)
                                        amb.navegador.ir(Tela.ENTRAR)
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível salvar a nova senha."
                                    } finally {
                                        ocupado = false
                                    }
                                }
                            },
                            habilitado = !ocupado && token.isNotBlank() && novaSenha.isNotBlank(),
                            variante = VarianteBotao.ACENTO,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TelaEstados(amb: Ambiente) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Etiqueta("Componentes e estados")
                MarcaTexto("Estados da interface", "Estados da interface", 38.sp)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Folha("Anúncios · carregando", Modifier.weight(1f)) {
                    Carregando("Carregando anúncios...")
                }
                Folha("Anúncios · erro", Modifier.weight(1f)) {
                    CaixaErroAuth("Não foi possível carregar os anúncios.")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Folha("Anúncios · categoria vazia", Modifier.weight(1f)) {
                    Text("Nenhum anúncio disponível nesta categoria.", color = Papel.tinta, fontSize = 15.sp)
                    PapelBotao(
                        "Seja o primeiro a anunciar",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = { amb.navegador.ir(Tela.ANUNCIAR) },
                        variante = VarianteBotao.ESCURO,
                    )
                }
                Folha("Anúncios · nenhum publicado", Modifier.weight(1f)) {
                    Text("Ainda não há anúncios publicados.", color = Papel.tinta, fontSize = 15.sp)
                    PapelBotao(
                        "Seja o primeiro a anunciar",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = { amb.navegador.ir(Tela.ANUNCIAR) },
                        variante = VarianteBotao.ESCURO,
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Folha("Detalhe · anúncio não encontrado", Modifier.weight(1f)) {
                    Text("Anúncio não encontrado. Ele pode ter sido removido.", color = Papel.tinta, fontSize = 15.sp)
                    PapelBotao(
                        "Ver todos os anúncios",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = { amb.navegador.ir(Tela.ANUNCIOS) },
                        variante = VarianteBotao.ESCURO,
                    )
                }
                Folha("Detalhe · sem contato", Modifier.weight(1f)) {
                    CaixaTracejada("O anunciante não informou um contato para este item.")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Folha("Card · sem foto", Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(Formas.anuncio)
                            .background(Papel.fotoFundo)
                            .hachuraFoto()
                            .border(2.dp, Papel.tinta, Formas.anuncio),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Sem foto", color = Papel.textoSecundario, fontSize = 13.sp)
                    }
                }
                Folha("Botões · enviando", Modifier.weight(1f)) {
                    PapelBotao("Entrando...", modifier = Modifier.fillMaxWidth(), habilitado = false)
                    PapelBotao("Criando conta...", modifier = Modifier.fillMaxWidth(), habilitado = false)
                    PapelBotao("Publicando...", modifier = Modifier.fillMaxWidth(), habilitado = false)
                }
            }
        }
    }
}

@Composable
private fun CabecalhoAuth() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(Papel.amarelo))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "desapego",
                    color = Papel.tinta,
                    fontFamily = Tipografia.mao,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                )
                Text(
                    ".",
                    color = Papel.verde,
                    fontFamily = Tipografia.mao,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun CartaoComTapa(
    maxLargura: Dp,
    corTapa: Color = Papel.amarelo,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().widthIn(max = maxLargura)) {
        PapelCartao(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), conteudo = conteudo)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .sombra(2.dp, 2.dp, forma = Formas.fita)
                .clip(Formas.fita)
                .background(corTapa)
                .border(2.dp, Papel.tinta, Formas.fita)
                .fillMaxWidth(0.9f)
                .height(14.dp),
        )
    }
}

@Composable
private fun LinkAuth(texto: String, aoClicar: () -> Unit) {
    Text(
        texto,
        color = Papel.verde,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(onClick = aoClicar),
    )
}

@Composable
private fun LinkSecundario(texto: String, aoClicar: () -> Unit) {
    Text(
        texto,
        color = Papel.textoSecundario,
        fontSize = 11.sp,
        modifier = Modifier.clickable(onClick = aoClicar),
    )
}

@Composable
private fun CaixaErroAuth(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Formas.erro)
            .background(Papel.fundoErro)
            .border(2.dp, Papel.erro, Formas.erro)
            .padding(12.dp),
    ) {
        Text(texto, color = Papel.erro, fontSize = 13.sp)
    }
}

private fun Modifier.bordaTracejada(): Modifier = drawBehind {
    val raio = 8.dp.toPx()
    val espaco = floatArrayOf(8.dp.toPx(), 6.dp.toPx())
    drawRoundRect(
        color = Papel.cinzaFuro,
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = CornerRadius(raio, raio),
        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(espaco)),
    )
}

@Composable
private fun CaixaTracejada(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Formas.mini)
            .background(Papel.edicao)
            .bordaTracejada()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto,
            color = Papel.textoSecundario,
            fontFamily = Tipografia.corpo,
            fontSize = 13.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CaixaChecklist() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Formas.mini)
            .background(Papel.edicao)
            .bordaTracejada()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ItemChecklist("✔", true, "De 8 a 72 caracteres")
        ItemChecklist("✔", true, "Uma letra maiúscula e uma minúscula")
        ItemChecklist("☐", false, "Um número")
        ItemChecklist("☐", false, "Um símbolo")
    }
}

@Composable
private fun ItemChecklist(marca: String, conferido: Boolean, texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            marca,
            color = if (conferido) Papel.verdeClaro else Papel.cinzaFuro,
            fontFamily = Tipografia.mono,
            fontSize = 16.sp,
        )
        Text(texto, color = Papel.textoSecundario, fontSize = 13.sp)
    }
}

@Composable
private fun Folha(
    rotulo: String,
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    PapelCartao(modifier = modifier.heightIn(min = 230.dp)) {
        Rotulo(rotulo)
        conteudo()
    }
}
