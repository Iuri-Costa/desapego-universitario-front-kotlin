package com.marketplace.desapego.shared

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
fun TelaDenuncias(amb: Ambiente) {
    var anuncioId by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf(EnumsApi.MOTIVOS_DENUNCIA.first()) }
    var descricao by remember { mutableStateOf("") }
    var itens by remember { mutableStateOf<List<DenunciaDto>>(emptyList()) }
    var selecionada by remember { mutableStateOf<DenunciaDto?>(null) }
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
            val resultado = amb.api.minhasDenuncias(page = pagina, size = 10)
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as denúncias."
        } finally {
            carregando = false
        }
    }

    LaunchedEffect(selecionada?.id) {
        val id = selecionada?.id ?: return@LaunchedEffect
        try {
            selecionada = amb.api.denuncia(id)
        } catch (_: Exception) {
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Denúncias",
                "Registre problemas em anúncios e acompanhe o andamento das solicitações enviadas.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Nova denúncia")
                CampoTexto("Identificador do anúncio", anuncioId) { anuncioId = it }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EnumsApi.MOTIVOS_DENUNCIA.forEach { nome ->
                        PapelChip(nome.replace('_', ' '), motivo == nome) { motivo = nome }
                    }
                }
                CampoTexto("Detalhes", descricao) { descricao = it }
                PapelBotao(
                    "Enviar denúncia", aoClicar = {
                        escopo.launch {
                            erro = null
                            aviso = null
                            try {
                                amb.api.denunciar(
                                    anuncioId = anuncioId,
                                    motivo = motivo,
                                    descricao = descricao.takeIf { it.isNotBlank() },
                                )
                                aviso = "Denúncia registrada para análise da moderação."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível registrar a denúncia."
                            }
                        }
                    },
                    habilitado = anuncioId.isNotBlank(),
                    destaque = true,
                )
                aviso?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item { TituloPagina("Histórico de denúncias", "Selecione um registro para consultar os detalhes.") }
        if (carregando) item { Carregando("Carregando denúncias...") }
        if (!carregando && erro == null && itens.isEmpty()) {
            item { EstadoVazio("Você ainda não registrou nenhuma denúncia.") }
        }
        items(itens, key = { it.id }) { denuncia ->
            PapelCartao {
                Etiqueta(denuncia.status)
                Text(denuncia.motivo, color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Anúncio: ${denuncia.anuncioId}", color = Papel.suave, fontSize = 12.sp)
                PapelBotao("Ver detalhes") { selecionada = denuncia }
                if (selecionada?.id == denuncia.id) {
                    denuncia.descricao?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Papel.tinta, fontSize = 13.sp)
                    }
                    Text("Registrada em ${denuncia.criadoEm}", color = Papel.suave, fontSize = 11.sp)
                    denuncia.resolvidaEm?.let { Text("Resolvida em $it", color = Papel.suave, fontSize = 11.sp) }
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
fun TelaAdmin(amb: Ambiente) {
    var status by remember { mutableStateOf<String?>(null) }
    var idAnuncio by remember { mutableStateOf("") }
    var statusResolucao by remember { mutableStateOf(EnumsApi.STATUS_DENUNCIA.first()) }
    var removerAnuncio by remember { mutableStateOf(false) }
    var itens by remember { mutableStateOf<List<DenunciaDto>>(emptyList()) }
    var pagina by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }
    val escopo = rememberCoroutineScope()

    LaunchedEffect(atualizar, pagina, status) {
        carregando = true
        erro = null
        try {
            val resultado = amb.api.adminDenuncias(status = status, page = pagina, size = 10)
            itens = resultado.content
            totalPaginas = resultado.totalPages.coerceAtLeast(1)
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar a fila de denúncias."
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
                "Administração",
                "Fila de moderação, resolução de denúncias e ações sobre anúncios publicados.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Filtro da fila")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PapelChip("Todas", status == null) { status = null; pagina = 0 }
                    EnumsApi.STATUS_DENUNCIA.forEach { nome ->
                        PapelChip(nome, status == nome) { status = nome; pagina = 0 }
                    }
                }
            }
        }

        if (carregando) item { Carregando("Carregando a fila de moderação...") }
        erro?.let { mensagem -> item { EstadoErro(mensagem) { atualizar++ } } }
        items(itens, key = { it.id }) { denuncia ->
            PapelCartao {
                Etiqueta("${denuncia.status} · ${denuncia.motivo}")
                Text("Anúncio ${denuncia.anuncioId}", color = Papel.tinta, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                denuncia.descricao?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = Papel.suave, fontSize = 13.sp)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EnumsApi.STATUS_DENUNCIA.forEach { nome ->
                        PapelChip(nome, statusResolucao == nome) { statusResolucao = nome }
                    }
                }
                PapelChip("Remover anúncio: ${if (removerAnuncio) "sim" else "não"} ", removerAnuncio) {
                    removerAnuncio = !removerAnuncio
                }
                PapelBotao(
                    "Resolver denúncia", aoClicar = {
                        escopo.launch {
                            try {
                                amb.api.resolverDenuncia(denuncia.id, statusResolucao, removerAnuncio)
                                aviso = "Denúncia ${denuncia.id} resolvida."
                                atualizar++
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível resolver a denúncia."
                            }
                        }
                    },
                    destaque = true,
                )
            }
        }

        item {
            PapelCartao {
                Etiqueta("Ações diretas sobre anúncio")
                CampoTexto("Identificador do anúncio", idAnuncio) { idAnuncio = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao(
                        "Aprovar", aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.moderarAnuncio(idAnuncio, true)
                                    aviso = "Anúncio aprovado na moderação."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível aprovar o anúncio."
                                }
                            }
                        },
                        habilitado = idAnuncio.isNotBlank(),
                    )
                    PapelBotao(
                        "Rejeitar", aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.moderarAnuncio(idAnuncio, false)
                                    aviso = "Anúncio marcado como não moderado."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível rejeitar o anúncio."
                                }
                            }
                        },
                        habilitado = idAnuncio.isNotBlank(),
                    )
                    PapelBotao(
                        "Remover", aoClicar = {
                            escopo.launch {
                                try {
                                    amb.api.adminRemoverAnuncio(idAnuncio)
                                    aviso = "Anúncio removido pela administração."
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível remover o anúncio."
                                }
                            }
                        },
                        habilitado = idAnuncio.isNotBlank(),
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

@Composable
fun TelaStatus(amb: Ambiente) {
    var saude by remember { mutableStateOf<String?>(null) }
    var actuatorSaude by remember { mutableStateOf<String?>(null) }
    var informacoes by remember { mutableStateOf<String?>(null) }
    var metricas by remember { mutableStateOf<String?>(null) }
    var contrato by remember { mutableStateOf<String?>(null) }
    var atualizar by remember { mutableIntStateOf(0) }

    LaunchedEffect(atualizar) {
        saude = try {
            amb.api.health().status
        } catch (e: Exception) {
            "Indisponível: ${e.message ?: "erro desconhecido"}"
        }
        actuatorSaude = try {
            amb.api.actuatorHealth()
        } catch (e: Exception) {
            "Indisponível: ${e.message ?: "erro desconhecido"}"
        }
        informacoes = try {
            amb.api.actuatorInfo()
        } catch (e: Exception) {
            "Indisponível: ${e.message ?: "erro desconhecido"}"
        }
        metricas = try {
            amb.api.actuatorMetrics()
        } catch (e: Exception) {
            "Indisponível: ${e.message ?: "erro desconhecido"}"
        }
        contrato = try {
            amb.api.openapi().take(4_000)
        } catch (e: Exception) {
            "Indisponível: ${e.message ?: "erro desconhecido"}"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Estado da API",
                "Diagnóstico das rotas de infraestrutura e do contrato publicado pela API v1.",
            )
        }
        item {
            PapelCartao {
                Etiqueta("Ambiente do cliente")
                LinhaResumo("Base da API", amb.api.baseUrl)
                LinhaResumo("Versão do cliente", appVersion)
                LinhaResumo("Versão da API", ApiConfig.API_VERSION)
                LinhaResumo("Sessão ativa", if (amb.api.logado) "Sim" else "Não")
                PapelBotao("Atualizar diagnóstico") { atualizar++ }
                PapelBotao("Abrir console de operações") { amb.navegador.ir(Tela.OPERACOES) }
            }
        }
        item {
            PapelCartao {
                Etiqueta("Health check")
                Text(saude ?: "Consultando...", color = Papel.tinta, fontSize = 13.sp)
            }
        }
        item {
            PapelCartao {
                Etiqueta("Actuator health")
                Text(actuatorSaude ?: "Consultando...", color = Papel.tinta, fontSize = 12.sp)
            }
        }
        item {
            PapelCartao {
                Etiqueta("Actuator info")
                Text(informacoes ?: "Consultando...", color = Papel.tinta, fontSize = 12.sp)
            }
        }
        item {
            PapelCartao {
                Etiqueta("Actuator metrics")
                Text(metricas ?: "Consultando...", color = Papel.tinta, fontSize = 12.sp)
            }
        }
        item {
            PapelCartao {
                Etiqueta("Contrato OpenAPI")
                Text(contrato ?: "Consultando...", color = Papel.tinta, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun TelaOperacoes(amb: Ambiente) {
    val secoes = remember { CatalogoOperacoes.secoes }
    var indiceSecao by remember { mutableIntStateOf(0) }
    var operacao by remember { mutableStateOf(secoes.first().operacoes.first()) }
    var valores = remember(operacao) { mutableStateMapOf<String, String>() }
    var resultado by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Console de operações",
                "Execução direta de todos os endpoints disponíveis no cliente da API v1.",
            )
        }
        item {
            PapelCartao {
                Etiqueta("Grupo")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    secoes.forEachIndexed { indice, secao ->
                        PapelChip(secao.titulo, indiceSecao == indice) {
                            indiceSecao = indice
                            operacao = secao.operacoes.first()
                            resultado = null
                            erro = null
                        }
                    }
                }
            }
        }
        item {
            PapelCartao {
                Etiqueta("Operação")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    secoes[indiceSecao].operacoes.forEach { itemOperacao ->
                        PapelChip(itemOperacao.titulo, operacao.titulo == itemOperacao.titulo) {
                            operacao = itemOperacao
                            resultado = null
                            erro = null
                        }
                    }
                }
                Text(operacao.descricao, color = Papel.suave, fontSize = 12.sp)
            }
        }
        item {
            PapelCartao {
                Etiqueta("Parâmetros")
                operacao.campos.forEach { campo ->
                    CampoTexto(campo.rotulo, valores[campo.chave].orEmpty()) {
                        valores[campo.chave] = it
                    }
                }
                PapelBotao(
                    "Executar", aoClicar = {
                        escopo.launch {
                            ocupado = true
                            resultado = null
                            erro = null
                            try {
                                resultado = amb.api.executarOperacao(operacao, valores.toMap())
                                amb.aoMudarSessao()
                                amb.aoAtualizarResumo()
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível executar a operação."
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    habilitado = !ocupado,
                    destaque = true,
                )
            }
        }
        resultado?.let { texto ->
            item {
                PapelCartao(modifier = Modifier.fillMaxWidth()) {
                    Etiqueta("Resultado")
                    Text(texto, color = Papel.tinta, fontSize = 12.sp)
                }
            }
        }
        erro?.let { texto ->
            item {
                PapelCartao(modifier = Modifier.fillMaxWidth()) {
                    Etiqueta("Falha na execução")
                    Text(texto, color = Papel.aviso, fontSize = 12.sp)
                }
            }
        }
    }
}

private suspend fun Api.executarOperacao(operacao: Operacao, parametros: Map<String, String>): String {
    val funcao = operacao.executar as suspend (Api, Map<String, String>) -> String
    return funcao(this, parametros)
}
