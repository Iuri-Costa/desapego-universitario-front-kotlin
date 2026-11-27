package com.marketplace.desapego.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun TelaEntrar(amb: Ambiente) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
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
                "Acesse sua conta",
                "Entre com o e-mail usado no cadastro para anunciar, negociar e acompanhar seus itens.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Credenciais")
                CampoTexto("E-mail", email) { email = it }
                CampoTexto("Senha", senha, aoMudar = { senha = it }, secreto = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelBotao(
                        "Entrar", aoClicar = {
                            escopo.launch {
                                ocupado = true
                                erro = null
                                mensagem = null
                                try {
                                    val resposta = amb.api.login(email, senha)
                                    mensagem = "Sessão iniciada. Tipo de acesso: ${resposta.tipo}."
                                    amb.aoMudarSessao()
                                    amb.navegador.reiniciar(Tela.PERFIL)
                                } catch (e: Exception) {
                                    erro = e.message ?: "Não foi possível iniciar a sessão."
                                } finally {
                                    ocupado = false
                                }
                            }
                        },
                        habilitado = !ocupado && email.isNotBlank() && senha.isNotBlank(),
                        destaque = true,
                    )
                    PapelBotao("Criar conta") { amb.navegador.ir(Tela.CRIAR_CONTA) }
                }
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Renovação de sessão")
                Text(
                    "Informe um refresh token válido para obter novas credenciais de acesso sem digitar a senha.",
                    color = Papel.suave,
                    fontSize = 13.sp,
                )
                CampoTexto("Refresh token", refresh) { refresh = it }
                PapelBotao(
                    "Renovar acesso", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                val resposta = amb.api.refresh(refresh)
                                mensagem = "Acesso renovado. Tipo de acesso: ${resposta.tipo}."
                                amb.aoMudarSessao()
                                amb.navegador.reiniciar(Tela.PERFIL)
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível renovar o acesso."
                            }
                        }
                    },
                    habilitado = refresh.isNotBlank(),
                )
                PapelBotao("Esqueci minha senha") { amb.navegador.ir(Tela.RECUPERAR_SENHA) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Privacidade")
                Text(
                    "Suas credenciais são usadas apenas para autenticar as chamadas à API. " +
                        "O aplicativo não armazena a senha após o ingresso.",
                    color = Papel.tinta,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
fun TelaCriarConta(amb: Ambiente) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirmacao by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Criar conta",
                "Cadastre-se para publicar anúncios e negociar com outros estudantes do campus.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Dados cadastrais")
                CampoTexto("Nome completo", nome) { nome = it }
                CampoTexto("E-mail institucional", email) { email = it }
                CampoTexto("Senha", senha, aoMudar = { senha = it }, secreto = true)
                CampoTexto("Confirmar senha", confirmacao, aoMudar = { confirmacao = it }, secreto = true)
                if (senha.isNotBlank() && senha != confirmacao) {
                    Text("As senhas informadas não coincidem.", color = Papel.aviso, fontSize = 12.sp)
                }
                PapelBotao(
                    "Concluir cadastro", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                val resposta = amb.api.cadastro(nome, email, senha)
                                mensagem = resposta.mensagem.ifBlank { "Cadastro realizado. Verifique seu e-mail para ativar a conta." }
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível concluir o cadastro."
                            }
                        }
                    },
                    habilitado = nome.isNotBlank() && email.isNotBlank() && senha.isNotBlank() && senha == confirmacao,
                    destaque = true,
                )
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Próximos passos")
                Text(
                    "Após o cadastro, confirme o endereço de e-mail para liberar o ingresso na plataforma.",
                    color = Papel.tinta,
                    fontSize = 13.sp,
                )
                PapelBotao("Verificar e-mail") { amb.navegador.ir(Tela.VERIFICAR_EMAIL) }
                PapelBotao("Já tenho conta") { amb.navegador.ir(Tela.ENTRAR) }
            }
        }
    }
}

@Composable
fun TelaVerificarEmail(amb: Ambiente) {
    var token by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Verificar e-mail",
                "Confirme seu endereço para ativar a conta e acessar todos os recursos da plataforma.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Token de verificação")
                CampoTexto("Token recebido por e-mail", token) { token = it }
                PapelBotao(
                    "Confirmar e-mail", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                amb.api.verificarEmail(token)
                                mensagem = "E-mail confirmado com sucesso."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível confirmar o e-mail."
                            }
                        }
                    },
                    habilitado = token.isNotBlank(),
                    destaque = true,
                )
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Reenviar confirmação")
                Text(
                    "Não recebeu o token? Solicite um novo envio para o e-mail cadastrado.",
                    color = Papel.suave,
                    fontSize = 13.sp,
                )
                CampoTexto("E-mail cadastrado", email) { email = it }
                PapelBotao(
                    "Reenviar", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                amb.api.reenviarVerificacao(email)
                                mensagem = "Solicitação registrada. Confira sua caixa de entrada."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível reenviar a confirmação."
                            }
                        }
                    },
                    habilitado = email.isNotBlank(),
                )
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
fun TelaRecuperarSenha(amb: Ambiente) {
    var email by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var confirmacao by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    val escopo = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Recuperar senha",
                "Solicite um token de recuperação e defina uma nova senha para o seu cadastro.",
            )
        }

        item {
            PapelCartao {
                Etiqueta("Solicitação")
                CampoTexto("E-mail cadastrado", email) { email = it }
                PapelBotao(
                    "Solicitar recuperação", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                amb.api.recuperarSenha(email)
                                mensagem = "Instruções enviadas para o e-mail informado."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível solicitar a recuperação."
                            }
                        }
                    },
                    habilitado = email.isNotBlank(),
                )
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Etiqueta("Nova senha")
                CampoTexto("Token de recuperação", token) { token = it }
                CampoTexto("Nova senha", novaSenha, aoMudar = { novaSenha = it }, secreto = true)
                CampoTexto("Confirmar nova senha", confirmacao, aoMudar = { confirmacao = it }, secreto = true)
                PapelBotao(
                    "Salvar nova senha", aoClicar = {
                        escopo.launch {
                            erro = null
                            mensagem = null
                            try {
                                amb.api.redefinirSenha(token, novaSenha)
                                mensagem = "Senha atualizada. Você já pode entrar com as novas credenciais."
                            } catch (e: Exception) {
                                erro = e.message ?: "Não foi possível atualizar a senha."
                            }
                        }
                    },
                    habilitado = token.isNotBlank() && novaSenha.isNotBlank() && novaSenha == confirmacao,
                    destaque = true,
                )
                mensagem?.let { Text(it, color = Papel.destaque, fontSize = 13.sp) }
                erro?.let { Text(it, color = Papel.aviso, fontSize = 13.sp) }
            }
        }

        item {
            PapelCartao {
                Text(
                    "Por segurança, não compartilhe o token de recuperação. ",
                    color = Papel.tinta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                PapelBotao("Voltar para ingresso") { amb.navegador.ir(Tela.ENTRAR) }
            }
        }
    }
}

@Composable
fun TelaEstados(amb: Ambiente) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().papelRulado().padding(0.dp),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TituloPagina(
                "Estados da interface",
                "Referência visual dos componentes usados em todas as telas do aplicativo.",
            )
        }
        item {
            PapelCartao {
                Etiqueta("Ações")
                PapelBotao("Ação principal", aoClicar = {}, destaque = true)
                PapelBotao("Ação secundária", aoClicar = {})
                PapelBotao("Ação indisponível", aoClicar = {}, habilitado = false)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PapelChip("Selecionado", true) {}
                    PapelChip("Disponível", false) {}
                }
            }
        }
        item { Carregando() }
        item { EstadoVazio("Nenhum item foi encontrado para os critérios informados.", "Limpar filtros") {} }
        item { EstadoErro("Não foi possível concluir a solicitação.") {} }
        item {
            PapelCartao {
                Etiqueta("Sessão")
                LinhaResumo("Base da API", amb.api.baseUrl)
                LinhaResumo("Versão do cliente", appVersion)
                LinhaResumo("Versão da API", ApiConfig.API_VERSION)
            }
        }
    }
}
