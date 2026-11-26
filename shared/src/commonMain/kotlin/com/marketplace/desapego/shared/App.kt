package com.marketplace.desapego.shared

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val api = remember { Api() }
    val secoes = remember { CatalogoOperacoes.secoes }

    var statusApi by remember { mutableStateOf("verificando...") }
    var secaoAtual by remember { mutableIntStateOf(0) }
    var logado by remember { mutableStateOf(api.logado) }
    var vitrine by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var vitrineErro by remember { mutableStateOf<String?>(null) }
    var recarregarVitrine by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { api.fechar() }
    }

    LaunchedEffect(Unit) {
        statusApi = try {
            val saude = api.health()
            if (saude.status.equals("ok", ignoreCase = true)) "online" else saude.status
        } catch (e: Exception) {
            "offline: ${e.message ?: "erro desconhecido"}"
        }
    }

    LaunchedEffect(recarregarVitrine) {
        try {
            vitrine = api.buscarAnuncios(FiltroAnuncio(size = 8)).content
            vitrineErro = null
        } catch (e: Exception) {
            vitrineErro = e.message ?: "Não foi possível carregar os anúncios."
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Desapego Universitário")
                            Text(
                                "v$appVersion · API ${ApiConfig.API_VERSION} · ${platformName()}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    },
                    actions = {
                        Text(
                            text = "API $statusApi",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    CartaoSessao(
                        api = api,
                        logado = logado,
                        aoSessaoMudar = {
                            logado = api.logado
                            recarregarVitrine++
                        },
                    )
                }

                item {
                    Text("Console da API v1", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Escolha uma seção, informe os parâmetros e execute. " +
                            "As respostas são exibidas em texto.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        secoes.forEachIndexed { indice, secao ->
                            Button(
                                onClick = { secaoAtual = indice },
                                enabled = indice != secaoAtual,
                            ) {
                                Text(secao.titulo)
                            }
                        }
                    }
                }

                items(secoes[secaoAtual].operacoes, key = { "${secaoAtual}-${it.titulo}" }) { operacao ->
                    CartaoOperacao(
                        api = api,
                        operacao = operacao,
                        aoExecutar = {
                            logado = api.logado
                            recarregarVitrine++
                        },
                    )
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Vitrine pública", style = MaterialTheme.typography.titleMedium)
                                Button(onClick = { recarregarVitrine++ }) { Text("Recarregar") }
                            }
                            vitrineErro?.let { Text("Erro: $it") }
                            if (vitrine.isEmpty() && vitrineErro == null) {
                                Text("Nenhum anúncio em ${api.baseUrl}${ApiConfig.API_PREFIX}.")
                            }
                            vitrine.forEach { CartaoAnuncio(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoSessao(
    api: Api,
    logado: Boolean,
    aoSessaoMudar: () -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (logado) {
                Text("Sessão ativa", style = MaterialTheme.typography.titleMedium)
                Text("Access: ${api.tokenResumo}", style = MaterialTheme.typography.bodySmall)
                Text("Refresh: ${api.refreshResumo}", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        ocupado = true
                        escopo.launch {
                            try {
                                api.logout()
                                senha = ""
                                erro = null
                                aoSessaoMudar()
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível sair."
                                aoSessaoMudar()
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    enabled = !ocupado,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(if (ocupado) "Saindo..." else "Sair")
                }
            } else {
                Text("Entrar", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    label = { Text("Senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                Button(
                    onClick = {
                        ocupado = true
                        erro = null
                        escopo.launch {
                            try {
                                api.login(email, senha)
                                senha = ""
                                aoSessaoMudar()
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível entrar."
                            } finally {
                                ocupado = false
                            }
                        }
                    },
                    enabled = !ocupado && email.isNotBlank() && senha.isNotBlank(),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    Text(if (ocupado) "Entrando..." else "Entrar")
                }
            }
            erro?.let { Text("Erro: $it", modifier = Modifier.padding(top = 8.dp)) }
        }
    }
}

@Composable
private fun CartaoOperacao(
    api: Api,
    operacao: Operacao,
    aoExecutar: () -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var valores by remember(operacao.titulo) {
        mutableStateOf(operacao.campos.associate { it.chave to it.valorInicial })
    }
    var resposta by remember(operacao.titulo) { mutableStateOf<String?>(null) }
    var erro by remember(operacao.titulo) { mutableStateOf<String?>(null) }
    var ocupado by remember(operacao.titulo) { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(operacao.titulo, style = MaterialTheme.typography.titleMedium)
            Text(operacao.descricao, style = MaterialTheme.typography.bodySmall)

            operacao.campos.forEach { campo ->
                OutlinedTextField(
                    value = valores[campo.chave].orEmpty(),
                    onValueChange = { valores = valores + (campo.chave to it) },
                    label = { Text(campo.rotulo) },
                    singleLine = true,
                    visualTransformation = if (campo.secreto) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }

            Button(
                onClick = {
                    ocupado = true
                    resposta = null
                    erro = null
                    escopo.launch {
                        try {
                            resposta = operacao.executar.invoke(api, valores)
                            aoExecutar()
                        } catch (e: Exception) {
                            erro = e.message ?: "Falha ao executar a operação."
                        } finally {
                            ocupado = false
                        }
                    }
                },
                enabled = !ocupado,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Text(if (ocupado) "Executando..." else "Executar")
            }

            resposta?.let {
                Text("Resposta:", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            erro?.let {
                Text(
                    "Erro: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun CartaoAnuncio(anuncio: AnuncioDto) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(anuncio.titulo, fontWeight = FontWeight.Bold)
            Text(anuncio.preco?.let { "R$ $it" } ?: "Grátis / a combinar")
            Text(
                listOf(anuncio.categoria, anuncio.condicao, anuncio.campus, anuncio.status)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
