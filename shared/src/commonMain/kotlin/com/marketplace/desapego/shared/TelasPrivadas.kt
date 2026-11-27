package com.marketplace.desapego.shared

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
            nome = dados.nome
            contato = dados.contato.orEmpty()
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
        item {
            TituloPagina("Meu perfil", "Gerencie seus dados cadastrais e acompanhe seus anúncios.")
        }

        if (carregando) item { Carregando("Carregando seu perfil...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        perfil?.let { dados ->
            item {
                PapelCartao {
                    Etiqueta("Dados da conta")
                    LinhaResumo("Nome", dados.nome)
                    LinhaResumo("E-mail", dados.email)
                    LinhaResumo("Perfil de acesso", dados.role)
                    LinhaResumo("E-mail verificado", if (dados.emailVerificado) "Sim" else "Não")
                    LinhaResumo("Cadastro realizado em", dados.criadoEm)
                    LinhaResumo("Anúncios publicados", "${dados.totalAnuncios}")
                    LinhaResumo("Anúncios ativos", "${dados.anunciosAtivos}")
                    LinhaResumo("Favoritos", "${dados.favoritos}")
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Editar informações")
                    CampoTexto("Nome", nome) { nome = it }
                    CampoTexto("Contato", contato) { contato = it }
                    CampoTexto("Endereço do avatar", avatar) { avatar = it }
                    PapelBotao(
                        "Salvar alterações", aoClicar = {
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
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível salvar as alterações."
                                }
                            }
                        },
                        destaque = true,
                    )
                    aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                    erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Atalhos")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Publicar anúncio") { amb.navegador.ir(Tela.ANUNCIAR) }
                        PapelBotao("Favoritos") { amb.navegador.ir(Tela.FAVORITOS) }
                        PapelBotao("Reservas") { amb.navegador.ir(Tela.RESERVAS) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Mensagens") { amb.navegador.ir(Tela.MENSAGENS) }
                        PapelBotao("Notificações") { amb.navegador.ir(Tela.NOTIFICACOES) }
                        PapelBotao("Minhas denúncias") { amb.navegador.ir(Tela.DENUNCIAS) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Avaliações recebidas") {
                            amb.aoSelecionarUsuario(dados.id)
                            amb.navegador.ir(Tela.AVALIACOES)
                        }
                        if (dados.role.equals("ADMIN", ignoreCase = true)) {
                            PapelBotao("Administração") { amb.navegador.ir(Tela.ADMIN) }
                        }
                    }
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Encerrar sessão")
                    Text(
                        "Ao sair, as credenciais locais são descartadas e novas chamadas exigirão ingresso.",
                        color = Papel.suave,
                        fontSize = 13.sp,
                    )
                    PapelBotao(
                        "Sair da conta", aoClicar = {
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

        item { TituloPagina("Meus anúncios", "Acompanhe e mantenha suas publicações atualizadas.") }

        items(mei, key = { it.id }) { anuncio ->
            PapelCartao {
                Etiqueta("${anuncio.categoria} · ${anuncio.status}")
                Text(anuncio.titulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    anuncio.preco?.let { precoTexto(it) } ?: "Valor a combinar",
                    color = Papel.destaque,
                    fontSize = 13.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao("Ver detalhes") {
                        amb.aoSelecionarAnuncio(anuncio.id)
                        amb.navegador.ir(Tela.DETALHE)
                    }
                    PapelBotao("Editar") {
                        amb.aoSelecionarAnuncio(anuncio.id)
                        amb.navegador.ir(Tela.ANUNCIAR)
                    }
                    PapelBotao("Imagens") {
                        amb.aoSelecionarAnuncio(anuncio.id)
                        amb.navegador.ir(Tela.IMAGENS)
                    }
                }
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
fun TelaFavoritos(amb: Ambiente) {
    var itens by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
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
            val resultado = amb.api.meusFavoritos(page = pagina, size = 10)
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os favoritos."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Favoritos",
                "Itens salvos para acompanhamento. Remova da lista quando não forem mais relevantes.",
            )
        }
        if (carregando) item { Carregando("Carregando favoritos...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (!carregando && erro == null && itens.isEmpty()) {
            item { EstadoVazio("Você ainda não salvou nenhum anúncio nos favoritos.") }
        }
        items(itens, key = { it.id }) { anuncio ->
            PapelCartao {
                Etiqueta(anuncio.categoria.ifBlank { "Sem categoria" })
                Text(anuncio.titulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    anuncio.preco?.let { precoTexto(it) } ?: "Valor a combinar",
                    color = Papel.destaque,
                    fontSize = 13.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao("Ver detalhes") {
                        amb.aoSelecionarAnuncio(anuncio.id)
                        amb.navegador.ir(Tela.DETALHE)
                    }
                    PapelBotao("Remover") {
                        escopo.launch {
                            try {
                                amb.api.desfavoritar(anuncio.id)
                                aviso = "Item removido dos favoritos."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível remover o favorito."
                            }
                        }
                    }
                }
            }
        }
        aviso?.let { mensagem -> item { Text(mensagem, color = Papel.destaque, fontSize = 13.sp) } }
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
fun TelaMensagens(amb: Ambiente) {
    var conversas by remember { mutableStateOf<List<ConversaDto>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }

    LaunchedEffect(atualizar) {
        carregando = true
        erro = null
        try {
            conversas = amb.api.conversas()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as conversas."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Mensagens",
                "Converse diretamente com anunciantes e interessados sobre cada item.",
            )
        }
        if (carregando) item { Carregando("Carregando conversas...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (!carregando && erro == null && conversas.isEmpty()) {
            item { EstadoVazio("Nenhuma conversa iniciada. Abra um anúncio para enviar a primeira mensagem.") }
        }
        items(conversas, key = { "${it.anuncioId}-${it.outroUsuarioId}" }) { conversa ->
            PapelCartao(modifier = Modifier.clickable {
                amb.aoSelecionarConversa(conversa)
                amb.navegador.ir(Tela.CONVERSA)
            }) {
                Etiqueta(conversa.anuncioStatus.ifBlank { "Anúncio" })
                Text(conversa.anuncioTitulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                LinhaResumo("Participante", conversa.outroUsuarioNome.ifBlank { conversa.outroUsuarioId })
                Text(
                    conversa.ultimaMensagem.ifBlank { "Nenhuma mensagem registrada." },
                    color = Papel.suave,
                    fontSize = 13.sp,
                )
                Text(
                    "${conversa.mensagensNaoLidas} mensagem(ns) não lida(s) · ${conversa.ultimaMensagemEm}",
                    color = Papel.margem,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
fun TelaConversa(amb: Ambiente) {
    val conversa = amb.conversa
    var mensagens by remember { mutableStateOf<List<MensagemDto>>(emptyList()) }
    var texto by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, conversa) {
        if (conversa == null) return@LaunchedEffect
        carregando = true
        erro = null
        try {
            mensagens = amb.api.mensagens(conversa.anuncioId, conversa.compradorId)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as mensagens."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            PapelBotao("Voltar para mensagens") { amb.navegador.voltar() }
            if (conversa == null) {
                EstadoVazio("Selecione uma conversa na lista de mensagens.")
            } else {
                TituloPagina(conversa.anuncioTitulo, "Conversa com ${conversa.outroUsuarioNome}.")
            }
        }
        if (carregando) item { Carregando("Carregando mensagens...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        items(mensagens, key = { it.id }) { mensagem ->
            PapelCartao {
                Etiqueta(if (mensagem.remetenteNome.isBlank()) mensagem.remetenteId else mensagem.remetenteNome)
                Text(mensagem.conteudo, color = Papel.tinta, fontSize = 14.sp)
                Text(mensagem.criadoEm, color = Papel.suave, fontSize = 11.sp)
                if (mensagem.lidaEm == null) {
                    PapelBotao("Marcar como lida") {
                        escopo.launch {
                            try {
                                amb.api.marcarMensagemLida(mensagem.id)
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível marcar a mensagem."
                            }
                        }
                    }
                }
            }
        }
        conversa?.let { atual ->
            item {
                PapelCartao {
                    Etiqueta("Nova mensagem")
                    CampoTexto("Escreva sua mensagem", texto) { texto = it }
                    PapelBotao(
                        "Enviar", aoClicar = {
                            escopo.launch {
                                erro = null
                                try {
                                    amb.api.enviarMensagem(
                                        anuncioId = atual.anuncioId,
                                        conteudo = texto,
                                        destinatarioId = atual.outroUsuarioId,
                                    )
                                    texto = ""
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível enviar a mensagem."
                                }
                            }
                        },
                        habilitado = texto.isNotBlank(),
                        destaque = true,
                    )
                    erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
                }
            }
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
            reservas = resultado.content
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
        item {
            TituloPagina(
                "Reservas",
                "Acompanhe os itens reservados e conclua a negociação após a entrega.",
            )
        }
        if (carregando) item { Carregando("Carregando reservas...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        if (!carregando && erro == null && reservas.isEmpty()) {
            item { EstadoVazio("Você ainda não possui reservas registradas.") }
        }
        items(reservas, key = { it.id }) { reserva ->
            PapelCartao {
                Etiqueta(reserva.status)
                Text(reserva.anuncioTitulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                LinhaResumo("Comprador", reserva.compradorNome.ifBlank { reserva.compradorId })
                LinhaResumo("Situação do anúncio", reserva.anuncioStatus.ifBlank { "Não informada" })
                LinhaResumo("Criada em", reserva.criadoEm)
                reserva.concluidaEm?.let { LinhaResumo("Concluída em", it) }
                reserva.canceladaEm?.let { LinhaResumo("Cancelada em", it) }
                reserva.expiradaEm?.let { LinhaResumo("Expirada em", it) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao("Concluir") {
                        escopo.launch {
                            try {
                                amb.api.concluir(reserva.anuncioId)
                                aviso = "Reserva concluída. O anúncio foi finalizado."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível concluir a reserva."
                            }
                        }
                    }
                    PapelBotao("Cancelar") {
                        escopo.launch {
                            try {
                                amb.api.cancelarReserva(reserva.anuncioId)
                                aviso = "Reserva cancelada."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível cancelar a reserva."
                            }
                        }
                    }
                    PapelBotao("Avaliar vendedor") {
                        amb.aoSelecionarAnuncio(reserva.anuncioId)
                        amb.aoSelecionarUsuario(reserva.vendedorId.orEmpty())
                        amb.navegador.ir(Tela.AVALIACOES)
                    }
                }
            }
        }
        aviso?.let { mensagem -> item { Text(mensagem, color = Papel.destaque, fontSize = 13.sp) } }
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
        item {
            TituloPagina(
                "Notificações",
                "Histórico de avisos sobre anúncios, mensagens e reservas da sua conta.",
            )
        }
        item {
            PapelCartao {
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
            PapelCartao {
                Etiqueta(notificacao.tipo.ifBlank { "Aviso" })
                Text(notificacao.titulo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(notificacao.mensagem, color = Papel.tinta, fontSize = 13.sp)
                Text(notificacao.criadoEm, color = Papel.suave, fontSize = 11.sp)
                if (notificacao.lidaEm == null) {
                    PapelBotao("Marcar como lida") {
                        escopo.launch {
                            try {
                                amb.api.marcarNotificacaoLida(notificacao.id)
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível marcar a notificação."
                            }
                        }
                    }
                }
            }
        }
        item {
            PapelCartao {
                Etiqueta("Dispositivo para push")
                CampoTexto("Token do dispositivo", token) { token = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao(
                        "Registrar", aoClicar = {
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
                        "Remover", aoClicar = {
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
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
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
