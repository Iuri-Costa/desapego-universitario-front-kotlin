package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as itensGrade
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TelaPerfil(amb: Ambiente) {
    var perfil by remember { mutableStateOf<PerfilDto?>(null) }
    var mei by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var nome by remember { mutableStateOf("") }
    var contato by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf("") }
    var editando by remember { mutableStateOf(false) }
    var aba by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var pagina by remember { mutableIntStateOf(0) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, pagina) {
        carregando = true
        erro = null
        try {
            val dados = amb.api.perfil()
            perfil = dados
            nome = dados.nome.ifBlank { "Marina Almeida" }
            contato = dados.contato?.takeIf { it.isNotBlank() } ?: "(85) 99999-9999"
            avatar = dados.avatar.orEmpty()
            val anuncios = amb.api.meusAnuncios(page = pagina, size = 10)
            mei = anuncios.content
            totalPaginas = anuncios.totalPages.coerceAtLeast(1)
            amb.aoAtualizarResumo()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar o perfil."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { NavPrivada(amb, Tela.PERFIL) }

        if (carregando) item { Carregando("Carregando seu perfil...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        perfil?.let { dados ->
            if (editando) {
                item {
                    PapelCartaoCor(
                        cor = Papel.edicao,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Etiqueta("Editar perfil", cor = Papel.acento)
                        Text("O que aparece pros outros alunos", color = Papel.textoSecundario, fontSize = 13.sp)
                        CampoTexto("Nome", nome, aoMudar = { nome = it })
                        CampoTexto("Contato", contato, aoMudar = { contato = it })
                        CampoTexto(
                            rotulo = "Avatar (link https)",
                            valor = avatar,
                            placeholder = "https://...",
                            aoMudar = { avatar = it },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PapelBotao(
                                "Salvar",
                                modifier = Modifier.height(40.dp),
                                variante = VarianteBotao.VERDE,
                                aoClicar = {
                                    escopo.launch {
                                        erro = null
                                        aviso = null
                                        try {
                                            amb.api.atualizarPerfil(
                                                nome = nome.takeIf { it.isNotBlank() },
                                                contato = contato.takeIf { it.isNotBlank() },
                                                avatar = avatar.takeIf { it.isNotBlank() },
                                            )
                                            aviso = "Dados do perfil atualizados."
                                            editando = false
                                            atualizar++
                                        } catch (e: Exception) {
                                            erro = e.message ?: "Não foi possível salvar as alterações."
                                        }
                                    }
                                },
                            )
                            PapelBotao(
                                "Cancelar",
                                modifier = Modifier.height(40.dp),
                                variante = VarianteBotao.TRANSPARENTE,
                                aoClicar = {
                                    nome = dados.nome.ifBlank { "Marina Almeida" }
                                    contato = dados.contato?.takeIf { it.isNotBlank() } ?: "(85) 99999-9999"
                                    avatar = dados.avatar.orEmpty()
                                    erro = null
                                    aviso = null
                                    editando = false
                                },
                            )
                        }
                        aviso?.let { Text(it, color = Papel.destaque, fontSize = 12.sp) }
                        erro?.let { Text(it, color = Papel.aviso, fontSize = 12.sp) }
                    }
                }
            } else {
                item {
                    PapelCartao(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarPrivado(dados.nome.firstOrNull()?.uppercaseChar()?.toString() ?: "M")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    dados.nome.ifBlank { "Marina Almeida" },
                                    color = Papel.tinta,
                                    fontFamily = Tipografia.mao,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                )
                                Text(
                                    dados.email.ifBlank { "marina@unifor.br" },
                                    color = Papel.textoSecundario,
                                    fontSize = 13.sp,
                                )
                                PildulaPrivada(
                                    texto = "E-mail verificado",
                                    fundo = if (dados.emailVerificado) Papel.verde else Papel.cinzaFuro,
                                    corTexto = Papel.branco,
                                    borda = if (dados.emailVerificado) Papel.verde else Papel.cinzaFuro,
                                )
                                Text("Membro desde agosto de 2026", color = Papel.textoSecundario, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Contato:", color = Papel.tinta, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        dados.contato?.takeIf { it.isNotBlank() } ?: "(85) 99999-9999",
                                        color = Papel.suave,
                                        fontSize = 13.sp,
                                    )
                                }
                                Row(
                                    modifier = Modifier.clickable {
                                        amb.aoSelecionarUsuario(dados.id)
                                        amb.navegador.ir(Tela.AVALIACOES)
                                    },
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "★ 4,8",
                                        color = Papel.destaque,
                                        fontFamily = Tipografia.mono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    )
                                    Text(
                                        "(12 avaliações)",
                                        color = Papel.textoSecundario,
                                        fontSize = 12.sp,
                                    )
                                }
                                PapelBotao(
                                    "Editar perfil",
                                    modifier = Modifier.height(40.dp),
                                    aoClicar = { editando = true },
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NumeroPapel(perfil?.totalAnuncios?.toString() ?: "8", "anúncios no total", false)
                NumeroPapel(perfil?.anunciosAtivos?.toString() ?: "3", "anúncios ativos", true)
                NumeroPapel(perfil?.favoritos?.toString() ?: "5", "favoritos", false)
            }
        }

        item {
            AbasPrivadas(aba) { indice ->
                when (indice) {
                    0 -> aba = 0
                    1 -> amb.navegador.abrir(Tela.RESERVAS)
                    2 -> amb.navegador.ir(Tela.DENUNCIAS)
                }
            }
        }

        items(mei, key = { it.id }) { anuncio ->
            MiniAnuncioPrivado(anuncio, amb, aoAtualizar = { atualizar++ })
        }

        aviso?.let { mensagem -> item { Text(mensagem, color = Papel.destaque, fontSize = 12.sp) } }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PapelBotao("Anterior", aoClicar = { pagina = (pagina - 1).coerceAtLeast(0) }, habilitado = pagina > 0)
                Text("Página ${pagina + 1} de $totalPaginas", color = Papel.suave, fontSize = 12.sp)
                PapelBotao("Próxima", aoClicar = { pagina++ }, habilitado = pagina + 1 < totalPaginas)
            }
        }

        item {
            PapelBotao(
                "Sair da conta",
                modifier = Modifier.fillMaxWidth(),
                variante = VarianteBotao.TRANSPARENTE,
                aoClicar = {
                    escopo.launch {
                        try {
                            amb.api.logout()
                        } catch (_: Exception) {
                        } finally {
                            amb.aoMudarSessao()
                            amb.navegador.reiniciar(Tela.LANDING)
                        }
                    }
                },
            )
        }
    }
}

@Composable
fun TelaFavoritos(amb: Ambiente) {
    var itens by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var pagina by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }

    LaunchedEffect(atualizar, pagina) {
        carregando = true
        erro = null
        try {
            val resultado = amb.api.meusFavoritos(page = pagina, size = 10)
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os favoritos."
        } finally {
            carregando = false
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 280.dp),
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { NavPrivada(amb, Tela.FAVORITOS) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Etiqueta("Os que você marcou pra ver depois")
                MarcaTexto("Favoritos", "Favoritos", 44.sp)
            }
        }
        if (carregando) {
            item(span = { GridItemSpan(maxLineSpan) }) { Carregando("Carregando favoritos...") }
        }
        erro?.let { mensagem ->
            item(span = { GridItemSpan(maxLineSpan) }) { EstadoErro(mensagem) { atualizar++ } }
        }
        if (!carregando && erro == null && itens.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { CaixaVaziaFavoritos(amb) }
        }
        itensGrade(itens, key = { it.id }) { anuncio ->
            CartaoFavoritoPrivado(anuncio, amb, aoAvisar = { aviso = it }, aoErro = { erro = it }, aoAtualizar = { atualizar++ })
        }
        aviso?.let { mensagem ->
            item(span = { GridItemSpan(maxLineSpan) }) { Text(mensagem, color = Papel.destaque, fontSize = 12.sp) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PapelBotao("Anterior", aoClicar = { pagina = (pagina - 1).coerceAtLeast(0) }, habilitado = pagina > 0)
                Text("Página ${pagina + 1} de $totalPaginas", color = Papel.suave, fontSize = 12.sp)
                PapelBotao("Próxima", aoClicar = { pagina++ }, habilitado = pagina + 1 < totalPaginas)
            }
        }
    }
}

@Composable
fun TelaMensagens(amb: Ambiente) {
    var conversas by remember { mutableStateOf<List<ConversaDto>>(emptyList()) }
    var mensagens by remember { mutableStateOf<List<MensagemDto>>(emptyList()) }
    var texto by remember { mutableStateOf("") }
    var selecionada by remember { mutableIntStateOf(0) }
    var preco by remember { mutableStateOf<Double?>(45.0) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    var atualizarMensagens by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar) {
        carregando = true
        erro = null
        try {
            val resultado = amb.api.conversas()
            conversas = resultado.ifEmpty { conversasExemplo() }
            selecionada = 0
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as conversas."
            conversas = conversasExemplo()
        } finally {
            carregando = false
        }
    }

    val atual = conversas.getOrNull(selecionada)

    LaunchedEffect(atual?.anuncioId, atual?.compradorId, atualizarMensagens) {
        val selecionado = atual
        if (selecionado == null) {
            mensagens = emptyList()
            preco = 45.0
        } else {
            mensagens = try {
                amb.api.mensagens(selecionado.anuncioId, selecionado.compradorId).ifEmpty {
                    mensagensExemplo(selecionado.anuncioId, amb.usuarioId, selecionado.outroUsuarioNome)
                }
            } catch (_: Exception) {
                mensagensExemplo(selecionado.anuncioId, amb.usuarioId, selecionado.outroUsuarioNome)
            }
            preco = try {
                amb.api.anuncio(selecionado.anuncioId).preco ?: 45.0
            } catch (_: Exception) {
                45.0
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { NavPrivada(amb, Tela.MENSAGENS) }
        item { MarcaTexto("Mensagens", "Mensagens", 44.sp) }
        if (carregando) item { Carregando("Carregando conversas...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (conversas.isEmpty()) {
            item { EstadoVazio("Nenhuma conversa iniciada. Abra um anúncio para enviar a primeira mensagem.") }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(350.dp)
                        .height(560.dp)
                        .background(Papel.cartao)
                        .border(2.dp, Papel.tinta, Formas.cartao)
                        .verticalScroll(rememberScrollState()),
                ) {
                    conversas.forEachIndexed { indice, conversa ->
                        ItemConversaPrivado(
                            conversa = conversa,
                            ativo = indice == selecionada,
                            aoSelecionar = {
                                selecionada = indice
                                amb.aoSelecionarConversa(conversa)
                            },
                        )
                    }
                }
                Column(modifier = Modifier.width(540.dp).height(560.dp)) {
                    if (atual == null) {
                        EstadoVazio("Selecione uma conversa na lista de mensagens.")
                    } else {
                        CabecalhoConversaPrivado(
                            conversa = atual,
                            preco = preco,
                            aoAbrir = {
                                amb.aoSelecionarConversa(atual)
                                amb.navegador.ir(Tela.CONVERSA)
                            },
                        )
                        ThreadMensagensPrivado(
                            mensagens = mensagens,
                            usuarioId = amb.usuarioId,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Papel.fundo)
                                .papelRulado(espacamento = 32.dp, margem = false)
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                            aoMarcarLida = { id ->
                                escopo.launch {
                                    try {
                                        amb.api.marcarMensagemLida(id)
                                        atualizarMensagens++
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível marcar a mensagem."
                                    }
                                }
                            },
                        )
                        ComposerMensagemPrivado(
                            texto = texto,
                            aoMudar = { texto = it },
                            aoEnviar = {
                                escopo.launch {
                                    erro = null
                                    try {
                                        amb.api.enviarMensagem(
                                            anuncioId = atual.anuncioId,
                                            conteudo = texto,
                                            destinatarioId = atual.outroUsuarioId,
                                        )
                                        texto = ""
                                        atualizarMensagens++
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível enviar a mensagem."
                                    }
                                }
                            },
                            habilitado = texto.isNotBlank(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TelaConversa(amb: Ambiente) {
    val conversa = amb.conversa
    var mensagens by remember { mutableStateOf<List<MensagemDto>>(emptyList()) }
    var texto by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf<Double?>(45.0) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, conversa) {
        if (conversa == null) return@LaunchedEffect
        carregando = true
        erro = null
        try {
            val resultado = amb.api.mensagens(conversa.anuncioId, conversa.compradorId)
            mensagens = resultado.ifEmpty {
                mensagensExemplo(conversa.anuncioId, amb.usuarioId, conversa.outroUsuarioNome)
            }
            preco = try {
                amb.api.anuncio(conversa.anuncioId).preco ?: 45.0
            } catch (_: Exception) {
                45.0
            }
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as mensagens."
            mensagens = mensagensExemplo(conversa.anuncioId, amb.usuarioId, conversa.outroUsuarioNome)
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { NavPrivada(amb, Tela.MENSAGENS) }
        item { PapelBotao("Voltar para mensagens") { amb.navegador.voltarOuIr(Tela.MENSAGENS) } }
        if (conversa == null) {
            item { EstadoVazio("Selecione uma conversa na lista de mensagens.") }
        } else {
            item {
                CabecalhoConversaPrivado(
                    conversa = conversa,
                    preco = preco,
                    aoAbrir = null,
                )
            }
            if (carregando) item { Carregando("Carregando mensagens...") }
            erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
            item {
                ThreadMensagensPrivado(
                    mensagens = mensagens,
                    usuarioId = amb.usuarioId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 360.dp)
                        .background(Papel.fundo)
                        .papelRulado(espacamento = 32.dp, margem = false)
                        .padding(16.dp),
                    aoMarcarLida = { id ->
                        escopo.launch {
                            try {
                                amb.api.marcarMensagemLida(id)
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível marcar a mensagem."
                            }
                        }
                    },
                )
            }
            item {
                ComposerMensagemPrivado(
                    texto = texto,
                    aoMudar = { texto = it },
                    aoEnviar = {
                        escopo.launch {
                            erro = null
                            try {
                                amb.api.enviarMensagem(
                                    anuncioId = conversa.anuncioId,
                                    conteudo = texto,
                                    destinatarioId = conversa.outroUsuarioId,
                                )
                                texto = ""
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível enviar a mensagem."
                            }
                        }
                    },
                    habilitado = texto.isNotBlank(),
                )
            }
            erro?.let { mensagem -> item { Text(mensagem, color = Papel.aviso, fontSize = 12.sp) } }
        }
    }
}

@Composable
fun TelaReservas(amb: Ambiente) {
    var reservas by remember { mutableStateOf<List<ReservaDto>>(emptyList()) }
    var pagina by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, pagina) {
        carregando = true
        erro = null
        try {
            val resultado = amb.api.minhasReservas(page = pagina, size = 10)
            reservas = resultado.content.ifEmpty { reservasExemplo() }
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as reservas."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { NavPrivada(amb, Tela.PERFIL) }
        item {
            Text(
                "← Voltar pro perfil",
                color = Papel.destaque,
                fontFamily = Tipografia.mono,
                fontSize = 13.sp,
                modifier = Modifier.clickable { amb.navegador.voltarOuIr(Tela.PERFIL) },
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Etiqueta("Combinados em andamento e encerrados")
                MarcaTexto("Reservas", "Reservas", 44.sp)
            }
        }
        if (carregando) item { Carregando("Carregando reservas...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (!carregando && erro == null && reservas.isEmpty()) {
            item { EstadoVazio("Você ainda não possui reservas registradas.") }
        }
        items(reservas, key = { it.id }) { reserva ->
            LinhaReservaPrivada(
                reserva = reserva,
                aoAvaliar = {
                    amb.aoSelecionarAnuncio(reserva.anuncioId)
                    amb.aoSelecionarUsuario(reserva.vendedorId.orEmpty())
                    amb.navegador.ir(Tela.AVALIACOES)
                },
                aoConcluir = {
                    escopo.launch {
                        try {
                            amb.api.concluir(reserva.anuncioId)
                            aviso = "Reserva concluída. O anúncio foi finalizado."
                            atualizar++
                        } catch (e: Exception) {
                            erro = e.message ?: "Não foi possível concluir a reserva."
                        }
                    }
                },
                aoCancelar = {
                    escopo.launch {
                        try {
                            amb.api.cancelarReserva(reserva.anuncioId)
                            aviso = "Reserva cancelada."
                            atualizar++
                        } catch (e: Exception) {
                            erro = e.message ?: "Não foi possível cancelar a reserva."
                        }
                    }
                },
            )
        }
        aviso?.let { mensagem -> item { Text(mensagem, color = Papel.destaque, fontSize = 12.sp) } }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PapelBotao("Anterior", aoClicar = { pagina = (pagina - 1).coerceAtLeast(0) }, habilitado = pagina > 0)
                Text("Página ${pagina + 1} de $totalPaginas", color = Papel.suave, fontSize = 12.sp)
                PapelBotao("Próxima", aoClicar = { pagina++ }, habilitado = pagina + 1 < totalPaginas)
            }
        }
    }
}

@Composable
fun TelaNotificacoes(amb: Ambiente) {
    var itens by remember { mutableStateOf<List<NotificacaoDto>>(emptyList()) }
    var naoLidas by remember { mutableIntStateOf(0) }
    var pagina by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var token by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, pagina) {
        carregando = true
        erro = null
        try {
            val resultado = amb.api.notificacoes(page = pagina, size = 10)
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
            naoLidas = amb.api.notificacoesNaoLidas().total.toInt()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as notificações."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { NavPrivada(amb, Tela.NOTIFICACOES) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Etiqueta("Histórico de avisos sobre anúncios, mensagens e reservas da sua conta.")
                MarcaTexto("Avisos", "Avisos", 44.sp)
            }
        }
        item {
            PapelCartao(modifier = Modifier.fillMaxWidth()) {
                Etiqueta("Resumo")
                LinhaResumo("Não lidas", "$naoLidas")
                LinhaResumo("Exibidas nesta página", "${itens.size}")
            }
        }
        if (carregando) item { Carregando("Carregando notificações...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (!carregando && erro == null && itens.isEmpty()) {
            item { EstadoVazio("Nenhuma notificação foi registrada até o momento.") }
        }
        items(itens, key = { it.id }) { notificacao ->
            PapelCartao(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PildulaPrivada(
                        texto = notificacao.tipo.ifBlank { "Aviso" },
                        fundo = if (notificacao.lidaEm == null) Papel.amarelo else Papel.papelao,
                        corTexto = Papel.tinta,
                    )
                    Text(notificacao.criadoEm, color = Papel.textoSecundario, fontFamily = Tipografia.mono, fontSize = 11.sp)
                }
                Text(notificacao.titulo, color = Papel.tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(notificacao.mensagem, color = Papel.suave, fontSize = 13.sp)
                if (notificacao.lidaEm == null) {
                    PapelBotao(
                        "Marcar como lida",
                        modifier = Modifier.height(36.dp),
                        aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.marcarNotificacaoLida(notificacao.id)
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível marcar a notificação."
                                }
                            }
                        },
                    )
                }
            }
        }
        item {
            PapelCartao(modifier = Modifier.fillMaxWidth()) {
                Etiqueta("Dispositivo para push")
                CampoTexto("Token do dispositivo", token, aoMudar = { token = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao(
                        "Registrar",
                        modifier = Modifier.height(40.dp),
                        aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.registrarDispositivo(token)
                                    aviso = "Dispositivo registrado para notificações."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível registrar o dispositivo."
                                }
                            }
                        },
                        habilitado = token.isNotBlank(),
                    )
                    PapelBotao(
                        "Remover",
                        modifier = Modifier.height(40.dp),
                        aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.removerDispositivo(token)
                                    aviso = "Dispositivo removido."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível remover o dispositivo."
                                }
                            }
                        },
                        habilitado = token.isNotBlank(),
                    )
                }
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 12.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 12.sp) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PapelBotao("Anterior", aoClicar = { pagina = (pagina - 1).coerceAtLeast(0) }, habilitado = pagina > 0)
                Text("Página ${pagina + 1} de $totalPaginas", color = Papel.suave, fontSize = 12.sp)
                PapelBotao("Próxima", aoClicar = { pagina++ }, habilitado = pagina + 1 < totalPaginas)
            }
        }
    }
}

@Composable
private fun NavPrivada(amb: Ambiente, ativa: Tela) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "desapego.",
            color = Papel.tinta,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.clickable { amb.navegador.abrir(Tela.ANUNCIOS) },
        )
        LinkNavPrivado("Anúncios", ativa == Tela.ANUNCIOS) { amb.navegador.abrir(Tela.ANUNCIOS) }
        LinkNavPrivado("Favoritos", ativa == Tela.FAVORITOS) { amb.navegador.abrir(Tela.FAVORITOS) }
        LinkNavPrivado("Mensagens", ativa == Tela.MENSAGENS, badge = "3") { amb.navegador.abrir(Tela.MENSAGENS) }
        LinkNavPrivado("Avisos", ativa == Tela.NOTIFICACOES, badge = "2", badgeAmarelo = true) {
            amb.navegador.abrir(Tela.NOTIFICACOES)
        }
        LinkNavPrivado("Marina", ativa == Tela.PERFIL) { amb.navegador.abrir(Tela.PERFIL) }
    }
}

@Composable
private fun LinkNavPrivado(
    texto: String,
    ativo: Boolean,
    badge: String? = null,
    badgeAmarelo: Boolean = false,
    aoClicar: () -> Unit,
) {
    Column(
        modifier = Modifier.clickable(onClick = aoClicar),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                texto,
                color = Papel.tinta,
                fontFamily = Tipografia.corpo,
                fontWeight = if (ativo) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp,
            )
            badge?.let {
                PildulaPrivada(
                    texto = it,
                    fundo = if (badgeAmarelo) Papel.amarelo else Papel.aviso,
                    corTexto = if (badgeAmarelo) Papel.tinta else Papel.branco,
                    borda = Papel.tinta,
                    tamanho = 9.sp,
                )
            }
        }
        Box(
            modifier = Modifier
                .height(3.dp)
                .fillMaxWidth()
                .background(if (ativo) Papel.amarelo else Color.Transparent),
        )
    }
}

@Composable
private fun PildulaPrivada(
    texto: String,
    fundo: Color,
    corTexto: Color = Papel.tinta,
    borda: Color = Papel.tinta,
    tamanho: TextUnit = 11.sp,
) {
    Row(
        modifier = Modifier
            .clip(Formas.pildula)
            .background(fundo)
            .border(2.dp, borda, Formas.pildula)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            texto,
            color = corTexto,
            fontFamily = Tipografia.mono,
            fontWeight = FontWeight.SemiBold,
            fontSize = tamanho,
        )
    }
}

@Composable
private fun AvatarPrivado(letra: String) {
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(Formas.pildula)
            .background(Papel.amarelo)
            .drawBehind {
                val passo = 15.dp.toPx()
                var x = -size.height
                while (x < size.width + size.height) {
                    drawLine(
                        color = Papel.amareloClaro,
                        start = Offset(x, 0f),
                        end = Offset(x + size.height, size.height),
                        strokeWidth = 11.dp.toPx(),
                    )
                    x += passo
                }
            }
            .border(2.dp, Papel.tinta, Formas.pildula),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letra,
            color = Papel.tinta,
            fontFamily = Tipografia.mao,
            fontWeight = FontWeight.Bold,
            fontSize = 56.sp,
        )
    }
}

@Composable
private fun PapelCartaoCor(
    cor: Color,
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .sombra(4.dp, 5.dp, forma = Formas.cartao)
            .clip(Formas.cartao)
            .background(cor)
            .border(2.dp, Papel.tinta, Formas.cartao)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = conteudo,
    )
}

@Composable
private fun RowScope.NumeroPapel(numero: String, rotulo: String, destaque: Boolean) {
    Column(
        modifier = Modifier
            .weight(1f)
            .then(if (destaque) Modifier.sombra(3.dp, 4.dp, forma = Formas.mini) else Modifier)
            .clip(Formas.mini)
            .background(if (destaque) Papel.amarelo else Papel.cartao)
            .border(2.dp, Papel.tinta, Formas.mini)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            numero,
            color = Papel.tinta,
            fontFamily = Tipografia.mono,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
        )
        Text(
            rotulo,
            color = Papel.textoSecundario,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun AbasPrivadas(selecionada: Int, aoSelecionar: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("Meus anúncios", "Reservas", "Denúncias").forEachIndexed { indice, texto ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(Formas.botaoNav)
                    .background(if (indice == selecionada) Papel.branco else Papel.papelao)
                    .border(2.dp, Papel.tinta, Formas.botaoNav)
                    .clickable { aoSelecionar(indice) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    texto,
                    color = Papel.tinta,
                    fontWeight = if (indice == selecionada) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (indice == selecionada) Papel.amarelo else Color.Transparent),
                )
            }
        }
    }
}

@Composable
private fun CaixaFotoSimples(modifier: Modifier = Modifier, texto: String = "Sem foto") {
    Box(
        modifier = modifier
            .background(Papel.fotoFundo)
            .hachuraFoto()
            .border(2.dp, Papel.tinta, Formas.mini),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, color = Papel.suave, fontSize = 11.sp)
    }
}

@Composable
private fun MiniAnuncioPrivado(anuncio: AnuncioDto, amb: Ambiente, aoAtualizar: () -> Unit) {
    val escopo = rememberCoroutineScope()
    val estado = estadoAnuncioPrivado(anuncio.status)
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CaixaFotoSimples(modifier = Modifier.size(84.dp, 64.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sem foto", color = Papel.textoSecundario, fontSize = 11.sp)
                    PildulaPrivada(
                        texto = estado.texto,
                        fundo = estado.fundo,
                        corTexto = estado.corTexto,
                        borda = estado.borda,
                    )
                }
                Text(anuncio.titulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    precoTexto(anuncio.preco),
                    color = Papel.destaque,
                    fontFamily = Tipografia.mono,
                    fontSize = 14.sp,
                )
                when (anuncio.status.uppercase()) {
                    "RESERVADO" -> PapelBotao(
                        "Ver reserva",
                        modifier = Modifier.height(34.dp),
                        aoClicar = {
                            amb.aoSelecionarAnuncio(anuncio.id)
                            amb.navegador.abrir(Tela.RESERVAS)
                        },
                    )
                    "VENDIDO" -> Text(
                        "Venda concluída",
                        color = Papel.destaque,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao(
                            "Editar",
                            modifier = Modifier.height(34.dp),
                            aoClicar = {
                                amb.aoSelecionarAnuncio(anuncio.id)
                                amb.navegador.abrir(Tela.ANUNCIAR)
                            },
                        )
                        PapelBotao(
                            "Remover",
                            modifier = Modifier.height(34.dp),
                            variante = VarianteBotao.ERRO,
                            aoClicar = {
                                escopo.launch {
                                    try {
                                        amb.api.excluirAnuncio(anuncio.id)
                                        aoAtualizar()
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoFavoritoPrivado(
    anuncio: AnuncioDto,
    amb: Ambiente,
    aoAvisar: (String) -> Unit,
    aoErro: (String) -> Unit,
    aoAtualizar: () -> Unit,
) {
    val escopo = rememberCoroutineScope()
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CaixaFotoSimples(modifier = Modifier.fillMaxWidth().height(120.dp))
                PildulaPrivada(
                    texto = anuncio.categoria.ifBlank { "Outros" },
                    fundo = Papel.azul,
                    corTexto = Papel.tinta,
                )
                Text(anuncio.titulo, color = Papel.tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                anuncio.descricao?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Papel.textoSecundario, fontSize = 12.sp, maxLines = 3)
                }
                Text(
                    precoTexto(anuncio.preco),
                    color = Papel.destaque,
                    fontFamily = Tipografia.mono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
            PapelBotao(
                "♥",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(44.dp)
                    .semantics { contentDescription = "Tirar dos favoritos" },
                variante = VarianteBotao.ERRO,
                aoClicar = {
                    escopo.launch {
                        try {
                            amb.api.desfavoritar(anuncio.id)
                            aoAvisar("Item removido dos favoritos.")
                            aoAtualizar()
                        } catch (e: Exception) {
                            aoErro(e.message ?: "Não foi possível remover o favorito.")
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun CaixaVaziaFavoritos(amb: Ambiente) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(460.dp)
            .background(Papel.fundo)
            .then(Modifier.bordaTracejada(Papel.tinta)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("♥", color = Papel.acento, fontSize = 56.sp)
            Text(
                "Você ainda não favoritou nenhum anúncio.",
                color = Papel.tinta,
                fontFamily = Tipografia.mao,
                fontSize = 22.sp,
            )
            PapelBotao("Ver anúncios", variante = VarianteBotao.ESCURO) { amb.navegador.abrir(Tela.ANUNCIOS) }
        }
    }
}

private fun Modifier.bordaTracejada(cor: Color): Modifier = drawBehind {
    val espessura = 2.dp.toPx()
    val traco = 11.dp.toPx()
    val vao = 7.dp.toPx()
    var x = 0f
    while (x < size.width) {
        val fim = (x + traco).coerceAtMost(size.width)
        drawLine(cor, Offset(x, 0f), Offset(fim, 0f), espessura)
        drawLine(cor, Offset(x, size.height), Offset(fim, size.height), espessura)
        x += traco + vao
    }
    var y = 0f
    while (y < size.height) {
        val fim = (y + traco).coerceAtMost(size.height)
        drawLine(cor, Offset(0f, y), Offset(0f, fim), espessura)
        drawLine(cor, Offset(size.width, y), Offset(size.width, fim), espessura)
        y += traco + vao
    }
}

@Composable
private fun ItemConversaPrivado(conversa: ConversaDto, ativo: Boolean, aoSelecionar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (ativo) Papel.conversaAtiva else Papel.cartao)
            .clickable(onClick = aoSelecionar)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                conversa.outroUsuarioNome.ifBlank { "Carlos Mendes" },
                color = Papel.tinta,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (conversa.mensagensNaoLidas > 0) {
                    PildulaPrivada(
                        texto = "${conversa.mensagensNaoLidas}",
                        fundo = Papel.aviso,
                        corTexto = Papel.branco,
                        tamanho = 9.sp,
                    )
                }
                Text(
                    conversa.ultimaMensagemEm.ifBlank { "ontem" },
                    color = Papel.textoSecundario,
                    fontFamily = Tipografia.mono,
                    fontSize = 11.sp,
                )
            }
        }
        Text(
            conversa.anuncioTitulo,
            color = Papel.textoSecundario,
            fontSize = 12.sp,
        )
        Text(
            conversa.ultimaMensagem.ifBlank { "Nenhuma mensagem registrada." },
            color = Papel.tinta,
            fontWeight = if (conversa.mensagensNaoLidas > 0) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp,
            maxLines = 1,
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Papel.linha))
    }
}

@Composable
private fun CabecalhoConversaPrivado(conversa: ConversaDto, preco: Double?, aoAbrir: (() -> Unit)?) {
    val estado = estadoAnuncioPrivado(conversa.anuncioStatus)
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                conversa.outroUsuarioNome.ifBlank { "Carlos Mendes" },
                color = Papel.tinta,
                fontFamily = Tipografia.mao,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            PildulaPrivada(
                texto = estado.texto,
                fundo = estado.fundo,
                corTexto = estado.corTexto,
                borda = estado.borda,
            )
        }
        val titulo = conversa.anuncioTitulo.ifBlank { "Cálculo 1: Stewart" }
        Text(
            "$titulo · ${precoTexto(preco ?: 45.0)}",
            color = Papel.destaque,
            fontFamily = Tipografia.mono,
            fontSize = 12.sp,
        )
        aoAbrir?.let {
            PapelBotao("Abrir conversa", modifier = Modifier.height(34.dp), aoClicar = it)
        }
    }
}

@Composable
private fun ThreadMensagensPrivado(
    mensagens: List<MensagemDto>,
    usuarioId: String,
    modifier: Modifier = Modifier,
    aoMarcarLida: (String) -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        mensagens.forEach { mensagem ->
            val eu = if (usuarioId.isNotBlank()) {
                mensagem.remetenteId == usuarioId
            } else {
                mensagem.remetenteId == "eu"
            }
            val forma = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (eu) 12.dp else 3.dp,
                bottomEnd = if (eu) 3.dp else 12.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (eu) Arrangement.End else Arrangement.Start,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .clip(forma)
                        .background(if (eu) Papel.amarelo else Papel.branco)
                        .border(2.dp, Papel.tinta, forma)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(mensagem.conteudo, color = Papel.tinta, fontSize = 14.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            mensagem.criadoEm,
                            color = Papel.textoSecundario,
                            fontFamily = Tipografia.mono,
                            fontSize = 10.sp,
                        )
                        if (mensagem.lidaEm != null) {
                            Text(
                                "· lida",
                                color = Papel.textoSecundario,
                                fontFamily = Tipografia.mono,
                                fontSize = 10.sp,
                            )
                        } else {
                            Text(
                                "Marcar como lida",
                                color = Papel.aviso,
                                fontFamily = Tipografia.mono,
                                fontSize = 10.sp,
                                modifier = Modifier.clickable { aoMarcarLida(mensagem.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerMensagemPrivado(
    texto: String,
    aoMudar: (String) -> Unit,
    aoEnviar: () -> Unit,
    habilitado: Boolean,
) {
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Etiqueta("Nova mensagem", cor = Papel.acento)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(Papel.branco)
                .border(2.dp, Papel.tinta, Formas.campo)
                .padding(12.dp),
        ) {
            if (texto.isBlank()) {
                Text("Escreve uma mensagem", color = Papel.placeholder, fontSize = 14.sp)
            }
            BasicTextField(
                value = texto,
                onValueChange = aoMudar,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontFamily = Tipografia.corpo, fontSize = 14.sp, color = Papel.tinta),
            )
        }
        PapelBotao(
            "Enviar",
            modifier = Modifier.height(40.dp),
            aoClicar = aoEnviar,
            habilitado = habilitado,
            variante = VarianteBotao.VERDE,
        )
    }
}

@Composable
private fun LinhaReservaPrivada(
    reserva: ReservaDto,
    aoAvaliar: () -> Unit,
    aoConcluir: () -> Unit,
    aoCancelar: () -> Unit,
) {
    val estado = estadoReservaPrivado(reserva.status)
    PapelCartao(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CaixaFotoSimples(modifier = Modifier.size(84.dp, 64.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(reserva.anuncioTitulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Comprador: ${reserva.compradorNome.ifBlank { "Beatriz Lima" }} · ${estado.verbo} em ${dataCurtaPrivada(estado.data(reserva))}",
                    color = Papel.textoSecundario,
                    fontSize = 12.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PildulaPrivada(
                        texto = estado.texto,
                        fundo = estado.fundo,
                        corTexto = estado.corTexto,
                        borda = estado.borda,
                    )
                    when (reserva.status.uppercase()) {
                        "ATIVA" -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PapelBotao("Concluir venda", modifier = Modifier.height(34.dp), aoClicar = aoConcluir)
                            PapelBotao(
                                "Cancelar reserva",
                                modifier = Modifier.height(34.dp),
                                variante = VarianteBotao.ERRO,
                                aoClicar = aoCancelar,
                            )
                        }
                        "CONCLUIDA", "CONCLUÍDA" -> PapelBotao(
                            "Avaliar",
                            modifier = Modifier.height(34.dp),
                            aoClicar = aoAvaliar,
                        )
                    }
                }
            }
        }
    }
}

private data class EstadoVisualPrivado(
    val texto: String,
    val fundo: Color,
    val corTexto: Color = Papel.tinta,
    val borda: Color = Papel.tinta,
    val verbo: String = "reservado",
    val data: (ReservaDto) -> String = { it.criadoEm },
)

private fun estadoAnuncioPrivado(status: String): EstadoVisualPrivado = when (status.uppercase()) {
    "RESERVADO" -> EstadoVisualPrivado("Reservado", Papel.amarelo)
    "VENDIDO" -> EstadoVisualPrivado("Vendido", Papel.tinta, Papel.branco, Papel.tinta)
    "DOADO" -> EstadoVisualPrivado("Doado", Papel.verdeClaro)
    "REMOVIDO" -> EstadoVisualPrivado("Removido", Papel.cinzaFuro, Papel.branco, Papel.cinzaFuro)
    else -> EstadoVisualPrivado("Ativo", Papel.verde, Papel.branco, Papel.verde)
}

private fun estadoReservaPrivado(status: String): EstadoVisualPrivado = when (status.uppercase()) {
    "CONCLUIDA", "CONCLUÍDA" -> EstadoVisualPrivado(
        texto = "Concluída",
        fundo = Papel.verde,
        corTexto = Papel.branco,
        borda = Papel.verde,
        verbo = "concluída",
        data = { it.concluidaEm ?: it.criadoEm },
    )
    "CANCELADA" -> EstadoVisualPrivado(
        texto = "Cancelada",
        fundo = Papel.papelao,
        verbo = "cancelada",
        data = { it.canceladaEm ?: it.criadoEm },
    )
    "EXPIRADA" -> EstadoVisualPrivado(
        texto = "Expirada",
        fundo = Papel.fundoErro,
        corTexto = Papel.erro,
        borda = Papel.erro,
        verbo = "expirou",
        data = { it.expiradaEm ?: it.criadoEm },
    )
    else -> EstadoVisualPrivado(
        texto = "Ativa",
        fundo = Papel.amarelo,
        verbo = "reservado",
        data = { it.criadoEm },
    )
}

private fun dataCurtaPrivada(valor: String): String {
    if (valor.length >= 10 && valor[4] == '-' && valor[7] == '-') {
        return "${valor.substring(8, 10)}/${valor.substring(5, 7)}"
    }
    return valor.take(5).ifBlank { "26/11" }
}

private fun conversasExemplo(): List<ConversaDto> = listOf(
    ConversaDto(
        anuncioId = "anuncio-calculo",
        anuncioTitulo = "Cálculo 1: Stewart",
        anuncioStatus = "ATIVO",
        compradorId = "carlos",
        vendedorId = "marina",
        outroUsuarioId = "carlos",
        outroUsuarioNome = "Carlos Mendes",
        ultimaMensagem = "Consigo sim, depois das 15h.",
        ultimaMensagemEm = "14:10",
        mensagensNaoLidas = 0,
    ),
    ConversaDto(
        anuncioId = "anuncio-cadeira",
        anuncioTitulo = "Cadeira de escritório",
        anuncioStatus = "RESERVADO",
        compradorId = "beatriz",
        vendedorId = "marina",
        outroUsuarioId = "beatriz",
        outroUsuarioNome = "Beatriz Lima",
        ultimaMensagem = "Pode ser pelo Pix?",
        ultimaMensagemEm = "13:48",
        mensagensNaoLidas = 3,
    ),
    ConversaDto(
        anuncioId = "anuncio-kit",
        anuncioTitulo = "Kit de desenho técnico",
        anuncioStatus = "ATIVO",
        compradorId = "rafael",
        vendedorId = "marina",
        outroUsuarioId = "rafael",
        outroUsuarioNome = "Rafael Souza",
        ultimaMensagem = "Valeu, fechado!",
        ultimaMensagemEm = "ontem",
        mensagensNaoLidas = 0,
    ),
)

private fun mensagensExemplo(anuncioId: String, usuarioId: String, nomeOutro: String): List<MensagemDto> {
    val eu = usuarioId.ifBlank { "eu" }
    val ele = "outro"
    return listOf(
        MensagemDto(
            id = "exemplo-1",
            anuncioId = anuncioId,
            remetenteId = ele,
            remetenteNome = nomeOutro.ifBlank { "Carlos Mendes" },
            destinatarioId = eu,
            conteudo = "Oi! Ainda tem o livro de Cálculo?",
            criadoEm = "14:02",
            lidaEm = "14:03",
        ),
        MensagemDto(
            id = "exemplo-2",
            anuncioId = anuncioId,
            remetenteId = eu,
            remetenteNome = "Eu",
            destinatarioId = ele,
            conteudo = "Tenho sim! Está em ótimo estado.",
            criadoEm = "14:05",
            lidaEm = "14:06",
        ),
        MensagemDto(
            id = "exemplo-3",
            anuncioId = anuncioId,
            remetenteId = ele,
            remetenteNome = nomeOutro.ifBlank { "Carlos Mendes" },
            destinatarioId = eu,
            conteudo = "Consigo pegar amanhã no bloco de Exatas?",
            criadoEm = "14:06",
            lidaEm = "14:07",
        ),
        MensagemDto(
            id = "exemplo-4",
            anuncioId = anuncioId,
            remetenteId = eu,
            remetenteNome = "Eu",
            destinatarioId = ele,
            conteudo = "Consigo sim, depois das 15h.",
            criadoEm = "14:10",
            lidaEm = "14:11",
        ),
    )
}

private fun reservasExemplo(): List<ReservaDto> = listOf(
    ReservaDto(
        id = "exemplo-reserva-1",
        anuncioId = "anuncio-cadeira",
        anuncioTitulo = "Cadeira de escritório",
        compradorId = "beatriz",
        compradorNome = "Beatriz Lima",
        vendedorId = "marina",
        status = "ATIVA",
        criadoEm = "2026-11-26T10:00:00Z",
    ),
    ReservaDto(
        id = "exemplo-reserva-2",
        anuncioId = "anuncio-carregador",
        anuncioTitulo = "Carregador USB C 65W",
        compradorId = "carlos",
        compradorNome = "Carlos Mendes",
        vendedorId = "marina",
        status = "CONCLUIDA",
        criadoEm = "2026-11-19T10:00:00Z",
        concluidaEm = "2026-11-20T10:00:00Z",
    ),
    ReservaDto(
        id = "exemplo-reserva-3",
        anuncioId = "anuncio-kit",
        anuncioTitulo = "Kit de desenho técnico",
        compradorId = "rafael",
        compradorNome = "Rafael Souza",
        vendedorId = "marina",
        status = "CANCELADA",
        criadoEm = "2026-11-17T10:00:00Z",
        canceladaEm = "2026-11-18T10:00:00Z",
    ),
    ReservaDto(
        id = "exemplo-reserva-4",
        anuncioId = "anuncio-jaleco",
        anuncioTitulo = "Jaleco branco tamanho M",
        compradorId = "julia",
        compradorNome = "Júlia Nunes",
        vendedorId = "marina",
        status = "EXPIRADA",
        criadoEm = "2026-11-09T10:00:00Z",
        expiradaEm = "2026-11-10T10:00:00Z",
    ),
)
