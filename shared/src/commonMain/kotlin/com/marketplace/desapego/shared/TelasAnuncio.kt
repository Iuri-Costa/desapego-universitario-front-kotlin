package com.marketplace.desapego.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TelaAnunciar(amb: Ambiente) {
    val id = amb.anuncioId
    var titulo by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(EnumsApi.CATEGORIAS.first()) }
    var descricao by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf("") }
    var fotoArquivo by remember { mutableStateOf<ArquivoFoto?>(null) }
    var temFotoExistente by remember { mutableStateOf(false) }
    var contato by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(EnumsApi.TIPOS.first()) }
    var condicao by remember { mutableStateOf(EnumsApi.CONDICOES.first()) }
    var campus by remember { mutableStateOf("") }
    var localRetirada by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(id.isNotBlank()) }
    var ocupado by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, id) {
        if (id.isBlank()) return@LaunchedEffect
        carregando = true
        erro = null
        try {
            val anuncio = amb.api.anuncio(id)
            titulo = anuncio.titulo
            preco = anuncio.preco?.let { decimalTexto(it) }.orEmpty()
            categoria = anuncio.categoria.ifBlank { EnumsApi.CATEGORIAS.first() }
            descricao = anuncio.descricao.orEmpty()
            foto = anuncio.imagem.orEmpty()
            temFotoExistente = anuncio.imagens.isNotEmpty() || anuncio.imagem?.isNotBlank() == true
            contato = anuncio.contato.orEmpty()
            tipo = anuncio.tipo.ifBlank { EnumsApi.TIPOS.first() }
            condicao = anuncio.condicao.ifBlank { EnumsApi.CONDICOES.first() }
            campus = anuncio.campus
            localRetirada = anuncio.localRetirada.orEmpty()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar o anúncio para edição."
        } finally {
            carregando = false
        }
    }

    val podePublicar = titulo.isNotBlank() &&
        precoDigitado(preco) != null &&
        contato.isNotBlank() &&
        (fotoArquivo != null || temFotoExistente)

    fun dto() = AnuncioRequestDto(
        titulo = titulo.trim(),
        preco = precoDigitado(preco) ?: 0.0,
        categoria = categoria,
        descricao = descricao.takeIf { it.isNotBlank() },
        contato = contato.takeIf { it.isNotBlank() },
        tipo = tipo,
        condicao = condicao,
        campus = campus.takeIf { it.isNotBlank() },
        localRetirada = localRetirada.takeIf { it.isNotBlank() },
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CabecalhoAnuncio()
        }

        item {
            PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                Etiqueta("Publicar novo item")
                MarcaTexto("Anunciar item", "Anunciar item", 38.sp)
                Text("Publicação em nome de Marina", color = Papel.textoSecundario, fontSize = 15.sp)

                CampoTexto("Título", titulo, placeholder = "Cálculo 1, Stewart") { titulo = it }
                CampoDescricao(descricao) { descricao = it }

                Etiqueta("Categoria")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnumsApi.CATEGORIAS.chunked(2).forEach { linha ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            linha.forEach { nome ->
                                TileCategoria(
                                    rotulo = rotuloCategoria(nome),
                                    selecionado = categoria == nome,
                                    modifier = Modifier.weight(1f),
                                ) { categoria = nome }
                            }
                        }
                    }
                }

                CampoTexto("Preço", preco, placeholder = "0,00") { preco = it }
                Text(
                    precoTexto(precoDigitado(preco) ?: 0.0),
                    color = Papel.destaque,
                    fontFamily = Tipografia.mono,
                    fontSize = 13.sp,
                )
                if (temFotoExistente && fotoArquivo == null) {
                    Text("Foto atual: $foto", color = Papel.textoSecundario, fontSize = 13.sp)
                }
                PapelBotao(
                    fotoArquivo?.nome?.let { "Foto selecionada: $it" }
                        ?: if (temFotoExistente) "Adicionar foto" else "Selecionar foto (obrigatória)",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escolherFoto { arquivo ->
                            if (arquivo != null) {
                                fotoArquivo = arquivo
                                aviso = "A foto ${arquivo.nome} está pronta para envio."
                            }
                        }
                    },
                    variante = VarianteBotao.TRANSPARENTE,
                )
                CampoTexto(
                    "Contato (WhatsApp ou e-mail)",
                    contato,
                    placeholder = "(85) 99999-9999 ou nome.sobrenome@unifor.br",
                ) { contato = it }

                Etiqueta("Detalhes da publicação")
                Etiqueta("Tipo")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnumsApi.TIPOS.forEach { nome ->
                        PapelChip(rotuloEnum(nome), tipo == nome) { tipo = nome }
                    }
                }
                Etiqueta("Estado de conservação")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnumsApi.CONDICOES.forEach { nome ->
                        PapelChip(rotuloEnum(nome), condicao == nome) { condicao = nome }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto("Campus", campus, modifier = Modifier.weight(1f), placeholder = "Campus") { campus = it }
                    CampoTexto(
                        "Local de retirada",
                        localRetirada,
                        modifier = Modifier.weight(1f),
                        placeholder = "Local de retirada",
                    ) { localRetirada = it }
                }

                if (carregando) Carregando("Carregando os dados do anúncio...")
                erro?.let { CaixaErroAnuncio(it) }
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                if (!podePublicar) {
                    Text(
                        "Preencha título, preço e contato, e selecione uma foto para publicar.",
                        color = Papel.textoSecundario,
                        fontSize = 12.sp,
                    )
                }
                PapelBotao(
                    if (ocupado) "Publicando..." else "Publicar anúncio",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escopo.launch {
                            ocupado = true
                            erro = null
                            aviso = null
                            try {
                                val novaPublicacao = id.isBlank()
                                val salvo = if (novaPublicacao) {
                                    amb.api.criarAnuncio(dto())
                                } else {
                                    amb.api.atualizarAnuncio(id, dto())
                                }
                                amb.aoSelecionarAnuncio(salvo.id)
                                val arquivo = fotoArquivo
                                if (arquivo == null) {
                                    aviso = "Anúncio atualizado com o identificador ${salvo.id}."
                                } else {
                                    try {
                                        amb.api.enviarImagem(
                                            salvo.id,
                                            arquivo.nome,
                                            arquivo.conteudo,
                                            arquivo.tipo,
                                        )
                                        aviso = "Anúncio publicado com a foto ${arquivo.nome}."
                                    } catch (e: Exception) {
                                        if (novaPublicacao) {
                                            runCatching { amb.api.excluirAnuncio(salvo.id) }
                                        }
                                        erro = "Não foi possível enviar a foto: ${e.message ?: "tente novamente"}."
                                    }
                                }
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível publicar agora. Tente novamente."
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    habilitado = !ocupado && podePublicar,
                    variante = VarianteBotao.ACENTO,
                )
                if (id.isNotBlank()) {
                    PapelBotao(
                        "Atualização parcial",
                        modifier = Modifier.fillMaxWidth(),
                        aoClicar = {
                            escopo.launch {
                                erro = null
                                aviso = null
                                try {
                                    amb.api.patchAnuncio(
                                        id,
                                        AnuncioPatchDto(
                                            titulo = titulo.takeIf { it.isNotBlank() },
                                            preco = precoDigitado(preco),
                                            categoria = categoria,
                                            descricao = descricao.takeIf { it.isNotBlank() },
                                            contato = contato.takeIf { it.isNotBlank() },
                                            tipo = tipo,
                                            condicao = condicao,
                                            campus = campus.takeIf { it.isNotBlank() },
                                            localRetirada = localRetirada.takeIf { it.isNotBlank() },
                                        ),
                                    )
                                    aviso = "Campos selecionados atualizados."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível aplicar a atualização parcial."
                                }
                            }
                        },
                        variante = VarianteBotao.TRANSPARENTE,
                    )
                }
            }
        }
    }
}

@Composable
fun TelaImagens(amb: Ambiente) {
    val id = amb.anuncioId
    var imagens by remember { mutableStateOf<List<ImagemDto>>(emptyList()) }
    var arquivo by remember { mutableStateOf<ArquivoFoto?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, id) {
        if (id.isBlank()) return@LaunchedEffect
        carregando = true
        erro = null
        try {
            imagens = amb.api.imagens(id)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as imagens do anúncio."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CabecalhoAnuncio()
        }

        item {
            PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                Etiqueta("Galeria do anúncio")
                MarcaTexto("Imagens do anúncio", "Imagens", 38.sp)
                Text(
                    "Organize as fotos do item e defina qual imagem aparece como capa da publicação.",
                    color = Papel.textoSecundario,
                    fontSize = 14.sp,
                )
            }
        }

        if (id.isBlank()) {
            item { EstadoVazio("Selecione um anúncio antes de gerenciar as imagens.") }
        }
        if (carregando) item { Carregando("Carregando imagens...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        items(imagens, key = { it.id }) { imagem ->
            PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                FotoAnuncio(
                    imagem.url,
                    "Foto ${imagem.ordem} do anúncio",
                    Modifier.fillMaxWidth().height(84.dp),
                    vazio = "Foto ${imagem.ordem}",
                )
                Etiqueta("Ordem ${imagem.ordem}${if (imagem.capa) " · capa" else ""}")
                Text(imagem.url, color = Papel.textoSecundario, fontFamily = Tipografia.mono, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!imagem.capa) {
                        PapelBotao(
                            "Definir como capa",
                            aoClicar = {
                                escopo.launch {
                                    try {
                                        amb.api.definirCapa(id, imagem.id)
                                        aviso = "Imagem definida como capa."
                                        atualizar++
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível definir a capa."
                                    }
                                }
                            },
                            variante = VarianteBotao.VERDE,
                        )
                    }
                    if (imagens.size > 1) {
                        PapelBotao(
                            "Excluir",
                            aoClicar = {
                                escopo.launch {
                                    try {
                                        amb.api.excluirImagem(id, imagem.id)
                                        aviso = "Imagem excluída do anúncio."
                                        atualizar++
                                    } catch (e: Exception) {
                                        erro = e.message ?: "Não foi possível excluir a imagem."
                                    }
                                }
                            },
                            variante = VarianteBotao.ERRO,
                        )
                    }
                }
                if (imagens.size == 1) {
                    Text(
                        "O anúncio precisa de ao menos uma foto. Envie outra imagem antes de excluir esta.",
                        color = Papel.textoSecundario,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        item {
            PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                Etiqueta("Enviar imagem")
                Text(
                    "Escolha uma foto do seu computador para anexar ao anúncio selecionado.",
                    color = Papel.textoSecundario,
                    fontSize = 13.sp,
                )
                PapelBotao(
                    arquivo?.nome?.let { "Foto selecionada: $it" } ?: "Selecionar foto do computador",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escolherFoto { escolhida ->
                            if (escolhida != null) {
                                arquivo = escolhida
                                aviso = "A foto ${escolhida.nome} está pronta para envio."
                            }
                        }
                    },
                    variante = VarianteBotao.TRANSPARENTE,
                )
                PapelBotao(
                    "Enviar foto",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        val escolhida = arquivo
                        if (escolhida != null) {
                            escopo.launch {
                                erro = null
                                aviso = null
                                try {
                                    val enviadas = amb.api.enviarImagem(
                                        id,
                                        escolhida.nome,
                                        escolhida.conteudo,
                                        escolhida.tipo,
                                    )
                                    aviso = if (enviadas.size == 1) {
                                        "1 imagem registrada com sucesso."
                                    } else {
                                        "${enviadas.size} imagens registradas com sucesso."
                                    }
                                    atualizar++
                                    arquivo = null
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível enviar a imagem."
                                }
                            }
                        }
                    },
                    habilitado = id.isNotBlank() && arquivo != null,
                    variante = VarianteBotao.ACENTO,
                )
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.erro, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
fun TelaAvaliacoes(amb: Ambiente) {
    var dados by remember { mutableStateOf<AvaliacoesDto?>(null) }
    var nota by remember { mutableStateOf("5") }
    var comentario by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, amb.usuarioId) {
        if (amb.usuarioId.isBlank()) return@LaunchedEffect
        carregando = true
        erro = null
        try {
            dados = amb.api.avaliacoes(amb.usuarioId)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as avaliações."
        } finally {
            carregando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CabecalhoAnuncio()
        }

        item {
            PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                Etiqueta("Registrar avaliação")
                MarcaTexto("Avaliações", "Avaliações", 38.sp)
                Text(
                    "Consulte a reputação do vendedor e registre sua experiência após a conclusão da negociação.",
                    color = Papel.textoSecundario,
                    fontSize = 14.sp,
                )
                CampoTexto("Nota de 1 a 5", nota, placeholder = "5") { nota = it }
                CampoTexto("Comentário", comentario, placeholder = "Descreva sua experiência com a negociação") { comentario = it }
                PapelBotao(
                    "Enviar avaliação",
                    modifier = Modifier.fillMaxWidth(),
                    aoClicar = {
                        escopo.launch {
                            erro = null
                            aviso = null
                            try {
                                amb.api.avaliar(
                                    anuncioId = amb.anuncioId,
                                    nota = nota.toIntOrNull() ?: 0,
                                    comentario = comentario.takeIf { it.isNotBlank() },
                                )
                                aviso = "Avaliação registrada."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível registrar a avaliação."
                            }
                        }
                    },
                    habilitado = amb.anuncioId.isNotBlank() && (nota.toIntOrNull() ?: 0) in 1..5,
                    variante = VarianteBotao.ACENTO,
                )
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.erro, fontSize = 13.sp) }
            }
        }

        if (carregando) item { Carregando("Carregando avaliações...") }

        dados?.let { dadosAvaliacoes ->
            item {
                PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                    Etiqueta("Resumo")
                    LinhaResumo("Média", decimalTexto(dadosAvaliacoes.media))
                    LinhaResumo("Total de avaliações", "${dadosAvaliacoes.total}")
                }
            }
            items(dadosAvaliacoes.avaliacoes, key = { it.id }) { avaliacao ->
                PapelCartao(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                    Etiqueta("Nota ${avaliacao.nota}", cor = Papel.verde)
                    avaliacao.comentario?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Papel.tinta, fontSize = 14.sp)
                    }
                    Text(
                        avaliacao.criadoEm,
                        color = Papel.textoSecundario,
                        fontFamily = Tipografia.mono,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CabecalhoAnuncio() {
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
private fun CampoDescricao(valor: String, aoMudar: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Rotulo("Descrição")
        OutlinedTextField(
            value = valor,
            onValueChange = aoMudar,
            placeholder = {
                Text(
                    "Estado de conservação, edição e outros detalhes relevantes para compradores",
                    color = Papel.placeholder,
                )
            },
            shape = Formas.campo,
            textStyle = TextStyle(fontFamily = Tipografia.corpo, fontSize = 16.sp, color = Papel.tinta),
            modifier = Modifier.fillMaxWidth().height(128.dp),
        )
    }
}

@Composable
private fun TileCategoria(
    rotulo: String,
    selecionado: Boolean,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit,
) {
    Box(
        modifier = modifier
            .graphicsLayer(rotationZ = if (selecionado) -1.5f else 0f)
            .then(if (selecionado) Modifier.sombra(3.dp, 3.dp, forma = Formas.categoria) else Modifier)
            .clip(Formas.categoria)
            .background(if (selecionado) Papel.amarelo else Papel.cartao)
            .border(2.dp, Papel.tinta, Formas.categoria)
            .clickable(onClick = aoClicar)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            rotulo,
            color = Papel.tinta,
            fontFamily = Tipografia.corpo,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CaixaErroAnuncio(texto: String) {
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

private fun precoDigitado(texto: String): Double? = texto.replace(",", ".").toDoubleOrNull()

private fun rotuloCategoria(valor: String): String = when (valor) {
    "LIVROS" -> "Livros"
    "ELETRONICOS" -> "Eletrônicos"
    "ENGENHARIA" -> "Engenharia"
    "COMPUTACAO" -> "Computação"
    "MOVEIS" -> "Móveis"
    "VESTUARIO" -> "Vestuário"
    "PAPELARIA" -> "Papelaria"
    "OUTROS" -> "Outros"
    else -> rotuloEnum(valor)
}

private fun rotuloEnum(valor: String): String =
    valor.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
