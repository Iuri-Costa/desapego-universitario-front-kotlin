package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TelaLanding(amb: Ambiente) {
    var total by remember { mutableIntStateOf(0) }
    var recentes by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }

    LaunchedEffect(atualizar) {
        carregando = true
        erro = null
        try {
            val pagina = amb.api.buscarAnuncios(FiltroAnuncio(size = 4))
            recentes = pagina.content
            total = pagina.totalElements.toInt()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os anúncios recentes."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            PapelCartao {
                Etiqueta("Marketplace acadêmico")
                Text(
                    "Desapego Universitário",
                    color = Papel.tinta,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Compre, venda e doe itens entre estudantes. " +
                        "As negociações são combinadas diretamente no campus, sem taxas e sem intermediários.",
                    color = Papel.suave,
                    fontSize = 14.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PapelBotao(
                        "Ver anúncios", aoClicar = { amb.navegador.ir(Tela.ANUNCIOS) },
                        destaque = true,
                    )
                    PapelBotao("Publicar anúncio") {
                        if (amb.logado) amb.navegador.ir(Tela.ANUNCIAR)
                        else amb.navegador.ir(Tela.ENTRAR)
                    }
                }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Números da comunidade")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    DestaqueNumero("$total", "anúncios publicados")
                    DestaqueNumero("${ApiConfig.API_VERSION.uppercase()}", "versão da API")
                    DestaqueNumero("${appVersion}", "versão do cliente")
                }
            }
        }

        item { TituloPagina("Anúncios recentes", "Os itens publicados mais recentemente no campus.") }

        if (carregando) item { Carregando("Consultando os anúncios publicados...") }

        erro?.let { mensagem ->
            item { EstadoErro(mensagem) { atualizar++ } }
        }

        items(recentes, key = { it.id }) { anuncio ->
            CartaoAnuncioResumo(anuncio) {
                amb.aoSelecionarAnuncio(anuncio.id)
                amb.navegador.ir(Tela.DETALHE)
            }
        }

        item {
            PapelCartao {
                Etiqueta("Como funciona")
                Passo("1", "Cadastre o item", "Informe título, categoria, estado de conservação e valor.")
                Passo("2", "Publique o anúncio", "A publicação fica disponível para toda a comunidade acadêmica.")
                Passo("3", "Combine a entrega", "Converse com o interessado e defina a retirada presencialmente.")
            }
        }

        item {
            PapelCartao {
                Etiqueta("Depoimentos")
                Text(
                    "A plataforma facilitou a venda de livros didáticos que estavam sem uso há dois semestres.",
                    color = Papel.tinta,
                    fontSize = 13.sp,
                )
                Text("Estudante do 4º semestre", color = Papel.suave, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Encontrei equipamentos de engenharia a preços justos, diretamente com colegas de curso.",
                    color = Papel.tinta,
                    fontSize = 13.sp,
                )
                Text("Estudante do 3º semestre", color = Papel.suave, fontSize = 11.sp)
            }
        }

        item {
            PapelCartao {
                Etiqueta("Economia circular")
                Text(
                    "Cada item reaproveitado reduz o descarte e amplia o acesso a materiais no campus.",
                    color = Papel.tinta,
                    fontSize = 14.sp,
                )
                PapelBotao("Publicar meu primeiro anúncio", aoClicar = {
                    if (amb.logado) amb.navegador.ir(Tela.ANUNCIAR)
                    else amb.navegador.ir(Tela.CRIAR_CONTA)
                }, destaque = true)
                PapelBotao("Consultar estado da API") { amb.navegador.ir(Tela.STATUS) }
            }
        }
    }
}

@Composable
private fun DestaqueNumero(numero: String, rotulo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(numero, color = Papel.tinta, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(rotulo, color = Papel.suave, fontSize = 10.sp)
    }
}

@Composable
private fun Passo(numero: String, titulo: String, descricao: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(numero, color = Papel.margem, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(titulo, color = Papel.tinta, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(descricao, color = Papel.suave, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CartaoAnuncioResumo(anuncio: AnuncioDto, aoAbrir: () -> Unit) {
    PapelCartao(modifier = Modifier.clickable(onClick = aoAbrir)) {
        CaixaFoto(anuncio)
        Etiqueta(anuncio.categoria.ifBlank { "Sem categoria" })
        Text(anuncio.titulo, color = Papel.tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        anuncio.descricao?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = Papel.suave, fontSize = 12.sp, maxLines = 2)
        }
        Text(
            if (anuncio.tipo == "DOACAO") "Doação" else anuncio.preco?.let { precoTexto(it) } ?: "Valor a combinar",
            color = Papel.destaque,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (anuncio.status.isNotBlank()) Etiqueta(anuncio.status)
    }
}

@Composable
private fun CaixaFoto(anuncio: AnuncioDto) {
    val temFoto = anuncio.imagem?.isNotBlank() == true || anuncio.imagens.isNotEmpty()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(Papel.forma)
            .background(if (temFoto) Papel.linha.copy(alpha = 0.35f) else Color.Transparent)
            .then(
                if (temFoto) Modifier else Modifier.drawBehindRiscas()
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (temFoto) "Imagem disponível no anúncio" else "Sem foto",
            color = Papel.suave,
            fontSize = 12.sp,
        )
    }
}

private fun Modifier.drawBehindRiscas(): Modifier = drawBehind {
    val passo = 9.dp.toPx()
    var x = -size.height
    while (x < size.width) {
        drawLine(
            color = Papel.linha,
            start = Offset(x, 0f),
            end = Offset(x + size.height, size.height),
            strokeWidth = 2.dp.toPx(),
        )
        x += passo
    }
}

@Composable
fun TelaAnuncios(amb: Ambiente) {
    var consulta by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf<String?>(null) }
    var tipo by remember { mutableStateOf<String?>(null) }
    var condicao by remember { mutableStateOf<String?>(null) }
    var precoMin by remember { mutableStateOf("") }
    var precoMax by remember { mutableStateOf("") }
    var ordenacao by remember { mutableStateOf(FiltroAnuncio().sort) }
    var pagina by remember { mutableIntStateOf(0) }
    var itens by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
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
            val resultado = amb.api.buscarAnuncios(
                FiltroAnuncio(
                    q = consulta.takeIf { it.isNotBlank() },
                    categoria = categoria,
                    tipo = tipo,
                    condicao = condicao,
                    precoMin = precoMin.toDoubleOrNull(),
                    precoMax = precoMax.toDoubleOrNull(),
                    page = pagina,
                    size = 10,
                    sort = ordenacao,
                ),
            )
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os anúncios."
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
                "Anúncios disponíveis",
                "Filtre por categoria, estado de conservação e faixa de valor.",
            )
        }

        item {
            PapelCartao {
                CampoTexto("Buscar por título ou descrição", consulta, aoMudar = { consulta = it })
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PapelChip("Todas", categoria == null) { categoria = null; pagina = 0 }
                    EnumsApi.CATEGORIAS.forEach { nome ->
                        PapelChip(nome.replace('_', ' '), categoria == nome) {
                            categoria = nome
                            pagina = 0
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EnumsApi.TIPOS.forEach { nome ->
                        PapelChip(nome, tipo == nome) { tipo = nome; pagina = 0 }
                    }
                    EnumsApi.CONDICOES.forEach { nome ->
                        PapelChip(nome, condicao == nome) { condicao = nome; pagina = 0 }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto("Valor mínimo", precoMin, aoMudar = { precoMin = it }, modifier = Modifier.weight(1f))
                    CampoTexto("Valor máximo", precoMax, aoMudar = { precoMax = it }, modifier = Modifier.weight(1f))
                }
                CampoTexto("Ordenação (ex.: preco,asc)", ordenacao, aoMudar = { ordenacao = it })
                PapelBotao("Aplicar filtros", aoClicar = { atualizar++ }, destaque = true)
                PapelBotao("Listar apenas esta categoria") {
                    val selecionada = categoria
                    if (selecionada == null) {
                        aviso = "Selecione uma categoria antes de usar este filtro."
                    } else {
                        escopo.launch {
                            try {
                                itens = amb.api.anunciosPorCategoria(selecionada)
                                aviso = "Listagem direta da categoria $selecionada."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível listar a categoria."
                            }
                        }
                    }
                }
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 12.sp) }
            }
        }

        if (carregando) item { Carregando("Consultando os anúncios...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        if (!carregando && erro == null && itens.isEmpty()) {
            item { EstadoVazio("Nenhum anúncio corresponde aos filtros selecionados.") }
        }

        items(itens, key = { it.id }) { anuncio ->
            PapelCartao {
                CaixaFoto(anuncio)
                Etiqueta(anuncio.categoria.ifBlank { "Sem categoria" })
                Text(anuncio.titulo, color = Papel.tinta, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (anuncio.tipo == "DOACAO") "Doação" else anuncio.preco?.let { precoTexto(it) } ?: "Valor a combinar",
                    color = Papel.destaque,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao("Ver detalhes", aoClicar = {
                        amb.aoSelecionarAnuncio(anuncio.id)
                        amb.navegador.ir(Tela.DETALHE)
                    })
                    PapelBotao("Favoritar") {
                        if (!amb.logado) {
                            amb.navegador.ir(Tela.ENTRAR)
                        } else {
                            escopo.launch {
                                try {
                                    amb.api.favoritar(anuncio.id)
                                    aviso = "Anúncio adicionado aos favoritos."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível favoritar o anúncio."
                                }
                            }
                        }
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
fun TelaDetalheAnuncio(amb: Ambiente) {
    var anuncio by remember { mutableStateOf<AnuncioDto?>(null) }
    var reserva by remember { mutableStateOf<ReservaDto?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    var precoEdicao by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf(EnumsApi.MOTIVOS_DENUNCIA.first()) }
    var descricaoDenuncia by remember { mutableStateOf("") }
    val escopo = rememberCoroutineScope()
    val id = amb.anuncioId

    LaunchedEffect(atualizar, id) {
        carregando = true
        erro = null
        try {
            anuncio = amb.api.anuncio(id)
            precoEdicao = anuncio?.preco?.toString().orEmpty()
            if (amb.logado) {
                reserva = try {
                    amb.api.reserva(id)
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar o anúncio."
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
            PapelBotao("Voltar para anúncios") { amb.navegador.voltar() }
        }

        if (carregando) item { Carregando("Carregando os detalhes do anúncio...") }

        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        anuncio?.let { item ->
            item {
                PapelCartao {
                    CaixaFoto(item)
                    Etiqueta(item.categoria.ifBlank { "Sem categoria" })
                    Text(item.titulo, color = Papel.tinta, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (item.tipo == "DOACAO") "Doação" else item.preco?.let { precoTexto(it) } ?: "Valor a combinar",
                        color = Papel.destaque,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    item.descricao?.takeIf { it.isNotBlank() }?.let {
                        Text("Descrição", color = Papel.suave, fontSize = 11.sp)
                        Text(it, color = Papel.tinta, fontSize = 14.sp)
                    }
                    LinhaResumo("Estado de conservação", item.condicao.ifBlank { "Não informado" })
                    LinhaResumo("Campus", item.campus.ifBlank { "Não informado" })
                    LinhaResumo("Local de retirada", item.localRetirada?.takeIf { it.isNotBlank() } ?: "A combinar")
                    LinhaResumo("Situação", item.status.ifBlank { "Não informada" })
                    LinhaResumo("Publicado em", item.criadoEm)
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Contato do anunciante")
                    Text(
                        item.contato?.takeIf { it.isNotBlank() }
                            ?: "O anunciante não informou um canal de contato. Use as mensagens da plataforma.",
                        color = Papel.tinta,
                        fontSize = 13.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Enviar mensagem") {
                            if (amb.logado) {
                                amb.navegador.ir(Tela.CONVERSA)
                            } else {
                                amb.navegador.ir(Tela.ENTRAR)
                            }
                        }
                        PapelBotao("Reservar item") {
                            escopo.launch {
                                try {
                                    amb.api.reservar(id)
                                    aviso = "Reserva registrada. Acompanhe em Reservas."
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível reservar o item."
                                }
                            }
                        }
                    }
                    reserva?.let {
                        LinhaResumo("Reserva atual", it.status)
                        PapelBotao("Cancelar reserva") {
                            escopo.launch {
                                try {
                                    amb.api.cancelarReserva(id)
                                    aviso = "Reserva cancelada."
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível cancelar a reserva."
                                }
                            }
                        }
                    }
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Favoritos e segurança")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Adicionar aos favoritos") {
                            escopo.launch {
                                try {
                                    amb.api.favoritar(id)
                                    aviso = "Anúncio salvo nos favoritos."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível salvar nos favoritos."
                                }
                            }
                        }
                        PapelBotao("Remover dos favoritos") {
                            escopo.launch {
                                try {
                                    amb.api.desfavoritar(id)
                                    aviso = "Anúncio removido dos favoritos."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível remover dos favoritos."
                                }
                            }
                        }
                    }
                    CampoTexto("Motivo da denúncia", motivo, aoMudar = { motivo = it })
                    CampoTexto("Detalhes (opcional)", descricaoDenuncia, aoMudar = { descricaoDenuncia = it })
                    PapelBotao("Enviar denúncia") {
                        escopo.launch {
                            try {
                                amb.api.denunciar(id, motivo, descricaoDenuncia)
                                aviso = "Denúncia registrada para análise."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível registrar a denúncia."
                            }
                        }
                    }
                }
            }

            item {
                PapelCartao {
                    Etiqueta("Ferramentas do anunciante")
                    CampoTexto("Novo preço", precoEdicao, aoMudar = { precoEdicao = it })
                    PapelBotao("Atualizar preço") {
                        escopo.launch {
                            try {
                                amb.api.patchAnuncio(
                                    id,
                                    AnuncioPatchDto(preco = precoEdicao.toDoubleOrNull()),
                                )
                                aviso = "Preço atualizado."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível atualizar o preço."
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PapelBotao("Editar anúncio") { amb.navegador.ir(Tela.ANUNCIAR) }
                        PapelBotao("Gerenciar imagens") { amb.navegador.ir(Tela.IMAGENS) }
                        PapelBotao("Remover anúncio") {
                            escopo.launch {
                                try {
                                    amb.api.excluirAnuncio(id)
                                    aviso = "Anúncio removido."
                                    amb.navegador.voltar()
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível remover o anúncio."
                                }
                            }
                        }
                    }
                }
            }
        }

        aviso?.let { mensagem -> item { Text(mensagem, color = Papel.destaque, fontSize = 13.sp) } }
    }
}
