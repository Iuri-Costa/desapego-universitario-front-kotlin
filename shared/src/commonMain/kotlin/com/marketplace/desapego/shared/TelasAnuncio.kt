package com.marketplace.desapego.shared

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
    var contato by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(EnumsApi.TIPOS.first()) }
    var condicao by remember { mutableStateOf(EnumsApi.CONDICOES.first()) }
    var campus by remember { mutableStateOf("") }
    var localRetirada by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(id.isNotBlank()) }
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
            preco = anuncio.preco?.toString().orEmpty()
            categoria = anuncio.categoria.ifBlank { EnumsApi.CATEGORIAS.first() }
            descricao = anuncio.descricao.orEmpty()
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

    fun dto() = AnuncioRequestDto(
        titulo = titulo.trim(),
        preco = preco.toDoubleOrNull() ?: 0.0,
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
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                if (id.isBlank()) "Publicar anúncio" else "Editar anúncio",
                "Descreva o item com clareza para facilitar a negociação com outros estudantes.",
            )
        }

        if (carregando) item { Carregando("Carregando os dados do anúncio...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }

        item {
            PapelCartao {
                Etiqueta("Identificação do item")
                CampoTexto("Título", titulo) { titulo = it }
                CampoTexto("Valor em reais", preco) { preco = it }
                CampoTexto("Descrição", descricao) { descricao = it }
                CampoTexto("Contato", contato) { contato = it }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Categoria")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EnumsApi.CATEGORIAS.forEach { nome ->
                        PapelChip(nome.replace('_', ' '), categoria == nome) { categoria = nome }
                    }
                }
                Etiqueta("Tipo de publicação")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnumsApi.TIPOS.forEach { nome ->
                        PapelChip(nome, tipo == nome) { tipo = nome }
                    }
                }
                Etiqueta("Estado de conservação")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EnumsApi.CONDICOES.forEach { nome ->
                        PapelChip(nome, condicao == nome) { condicao = nome }
                    }
                }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Retirada")
                CampoTexto("Campus", campus) { campus = it }
                CampoTexto("Local de retirada", localRetirada) { localRetirada = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao(
                        if (id.isBlank()) "Publicar" else "Salvar alterações",
                        aoClicar = {
                            escopo.launch {
                                erro = null
                                aviso = null
                                try {
                                    val salvo = if (id.isBlank()) {
                                        amb.api.criarAnuncio(dto())
                                    } else {
                                        amb.api.atualizarAnuncio(id, dto())
                                    }
                                    amb.aoSelecionarAnuncio(salvo.id)
                                    aviso = "Anúncio registrado com o identificador ${salvo.id}."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível salvar o anúncio."
                                }
                            }
                        },
                        habilitado = titulo.isNotBlank() && categoria.isNotBlank() && preco.toDoubleOrNull() != null,
                        destaque = true,
                    )
                    if (id.isNotBlank()) {
                        PapelBotao("Atualização parcial") {
                            escopo.launch {
                                erro = null
                                aviso = null
                                try {
                                    amb.api.patchAnuncio(
                                        id,
                                        AnuncioPatchDto(
                                            titulo = titulo.takeIf { it.isNotBlank() },
                                            preco = preco.toDoubleOrNull(),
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
                        }
                    }
                }
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
fun TelaImagens(amb: Ambiente) {
    val id = amb.anuncioId
    var imagens by remember { mutableStateOf<List<ImagemDto>>(emptyList()) }
    var nomeArquivo by remember { mutableStateOf("capa.png") }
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
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Imagens do anúncio",
                "Organize as fotos do item e defina qual imagem aparece como capa da publicação.",
            )
        }
        if (id.isBlank()) {
            item { EstadoVazio("Selecione um anúncio antes de gerenciar as imagens.") }
        }
        if (carregando) item { Carregando("Carregando imagens...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        items(imagens, key = { it.id }) { imagem ->
            PapelCartao {
                Etiqueta("Ordem ${imagem.ordem}${if (imagem.capa) " · capa" else ""}")
                Text(imagem.url, color = Papel.tinta, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!imagem.capa) {
                        PapelBotao("Definir como capa") {
                            escopo.launch {
                                try {
                                    amb.api.definirCapa(id, imagem.id)
                                    aviso = "Imagem definida como capa."
                                    atualizar++
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível definir a capa."
                                }
                            }
                        }
                    }
                    PapelBotao("Excluir") {
                        escopo.launch {
                            try {
                                amb.api.excluirImagem(id, imagem.id)
                                aviso = "Imagem excluída do anúncio."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível excluir a imagem."
                            }
                        }
                    }
                }
            }
        }
        item {
            PapelCartao {
                Etiqueta("Enviar imagem")
                Text(
                    "O cliente envia uma imagem PNG de referência já incluída no aplicativo. " +
                        "Use esta ação para validar o fluxo de envio do anúncio selecionado.",
                    color = Papel.suave,
                    fontSize = 13.sp,
                )
                CampoTexto("Nome do arquivo", nomeArquivo) { nomeArquivo = it }
                PapelBotao(
                    "Enviar", aoClicar = {
                        escopo.launch {
                            erro = null
                            aviso = null
                            try {
                                val enviadas = amb.api.enviarImagem(id, nomeArquivo, PNG_TESTE)
                                aviso = "${enviadas.size} imagem(ns) enviada(s) com sucesso."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível enviar a imagem."
                            }
                        }
                    },
                    habilitado = id.isNotBlank() && nomeArquivo.isNotBlank(),
                    destaque = true,
                )
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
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
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Avaliações",
                "Consulte a reputação do vendedor e registre sua experiência após a conclusão da negociação.",
            )
        }
        item {
            PapelCartao {
                Etiqueta("Registrar avaliação")
                CampoTexto("Nota de 1 a 5", nota) { nota = it }
                CampoTexto("Comentário", comentario) { comentario = it }
                PapelBotao(
                    "Enviar avaliação", aoClicar = {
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
                    destaque = true,
                )
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }
        if (carregando) item { Carregando("Carregando avaliações...") }
        dados?.let { dadosAvaliacoes ->
            item {
                PapelCartao {
                    Etiqueta("Resumo")
                    LinhaResumo("Média", decimalTexto(dadosAvaliacoes.media))
                    LinhaResumo("Total de avaliações", "${dadosAvaliacoes.total}")
                }
            }
            items(dadosAvaliacoes.avaliacoes, key = { it.id }) { avaliacao ->
                PapelCartao {
                    Text("Nota ${avaliacao.nota}", color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    avaliacao.comentario?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Papel.tinta, fontSize = 13.sp)
                    }
                    Text(avaliacao.criadoEm, color = Papel.suave, fontSize = 11.sp)
                }
            }
        }
    }
}
