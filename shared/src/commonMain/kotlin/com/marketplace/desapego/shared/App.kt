package com.marketplace.desapego.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.launch

private enum class Modo {
    TODOS,
    MEUS,
}

private const val PNG_TESTE_BASE64 =
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII="

@OptIn(ExperimentalEncodingApi::class)
private val PNG_TESTE: ByteArray by lazy { Base64.decode(PNG_TESTE_BASE64) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val api = remember { Api() }

    var anuncios by remember { mutableStateOf<List<AnuncioDto>>(emptyList()) }
    var statusApi by remember { mutableStateOf("verificando...") }
    var modo by remember { mutableStateOf(Modo.TODOS) }
    var logado by remember { mutableStateOf(api.logado) }
    var emailLogado by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var tentativa by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { api.fechar() }
    }

    LaunchedEffect(Unit) {
        statusApi = try {
            val saúde = api.health()
            if (saúde.status.equals("ok", ignoreCase = true)) "online" else saúde.status
        } catch (e: Exception) {
            "offline: ${e.message ?: "erro desconhecido"}"
        }
    }

    LaunchedEffect(modo, tentativa, logado) {
        carregando = true
        erro = null
        try {
            anuncios = if (logado && modo == Modo.MEUS) api.meusAnuncios() else api.listarAnuncios()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os anúncios."
        } finally {
            carregando = false
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Desapego Universitário") },
                    actions = {
                        Text(
                            text = "${platformName()} · API $statusApi",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    CartaoSessao(
                        api = api,
                        logado = logado,
                        emailLogado = emailLogado,
                        aoLogar = { email ->
                            emailLogado = email
                            logado = true
                            modo = Modo.TODOS
                        },
                        aoSair = {
                            logado = false
                            modo = Modo.TODOS
                            anuncios = emptyList()
                            tentativa++
                        },
                        aoErro = { mensagem -> erro = mensagem },
                    )
                }

                if (logado) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { modo = Modo.TODOS },
                                enabled = modo != Modo.TODOS,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Todos os anúncios")
                            }
                            Button(
                                onClick = { modo = Modo.MEUS },
                                enabled = modo != Modo.MEUS,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Meus anúncios")
                            }
                        }
                    }

                    item {
                        CartaoUpload(
                            api = api,
                            aoEnviar = { mensagem -> erro = mensagem },
                        )
                    }
                }

                when {
                    carregando -> item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator()
                            Text("Carregando anúncios...", modifier = Modifier.padding(top = 8.dp))
                        }
                    }

                    erro != null -> item {
                        val mensagem = erro!!
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Erro: $mensagem")
                            Button(onClick = { tentativa++ }, modifier = Modifier.padding(top = 8.dp)) {
                                Text("Tentar novamente")
                            }
                        }
                    }

                    anuncios.isEmpty() -> item {
                        Text("Nenhum anúncio encontrado em ${api.baseUrl}.")
                    }

                    else -> items(anuncios, key = { it.id }) { anuncio ->
                        CartaoAnuncio(anuncio)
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
    emailLogado: String,
    aoLogar: (String) -> Unit,
    aoSair: () -> Unit,
    aoErro: (String) -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var email by remember { mutableStateOf(emailLogado) }
    var senha by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (logado) {
                Text("Logado como $emailLogado", style = MaterialTheme.typography.titleMedium)
                Button(onClick = {
                    api.logout()
                    senha = ""
                    aoSair()
                }) {
                    Text("Sair")
                }
                return@Column
            }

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
                    escopo.launch {
                        try {
                            api.login(email, senha)
                            aoLogar(email.trim())
                        } catch (e: Exception) {
                            aoErro(e.message ?: "Não foi possível entrar.")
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
    }
}

@Composable
private fun CartaoUpload(
    api: Api,
    aoEnviar: (String) -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var anuncioId by remember { mutableStateOf("") }
    var url by remember { mutableStateOf<String?>(null) }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Enviar imagem de teste", style = MaterialTheme.typography.titleMedium)
            Text(
                "Gera um PNG 1x1 e envia para o anúncio informado. A URL retornada já é a pública do R2.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
            OutlinedTextField(
                value = anuncioId,
                onValueChange = { anuncioId = it },
                label = { Text("ID do anúncio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
            Button(
                onClick = {
                    ocupado = true
                    mensagem = null
                    url = null
                    escopo.launch {
                        try {
                            val imagens = api.enviarImagem(
                                anuncioId = anuncioId,
                                nomeArquivo = "teste.png",
                                conteudo = PNG_TESTE,
                            )
                            url = imagens.firstOrNull()?.url
                            if (url == null) mensagem = "O backend não retornou nenhuma imagem."
                        } catch (e: Exception) {
                            mensagem = e.message ?: "Não foi possível enviar a imagem."
                        } finally {
                            ocupado = false
                        }
                    }
                },
                enabled = !ocupado && anuncioId.isNotBlank(),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Text(if (ocupado) "Enviando..." else "Enviar PNG")
            }
            url?.let { Text("URL: $it", modifier = Modifier.padding(top = 8.dp)) }
            mensagem?.let { Text("Erro: $it", modifier = Modifier.padding(top = 8.dp)) }
        }
    }
}

@Composable
private fun CartaoAnuncio(anuncio: AnuncioDto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = anuncio.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = anuncio.preco?.let { "R$ $it" } ?: "Grátis / a combinar",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = listOf(anuncio.categoria, anuncio.condicao, anuncio.campus)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
            if (!anuncio.descricao.isNullOrBlank()) {
                Text(
                    text = anuncio.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Text(
                text = "📷 ${anuncio.imagens.size} foto(s)",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
