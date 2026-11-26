package com.marketplace.desapego.shared

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

private const val PNG_TESTE_BASE64 =
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII="

@OptIn(ExperimentalEncodingApi::class)
private val PNG_TESTE: ByteArray by lazy { Base64.decode(PNG_TESTE_BASE64) }

data class CampoOperacao(
    val chave: String,
    val rotulo: String,
    val valorInicial: String = "",
    val secreto: Boolean = false,
)

data class Operacao(
    val titulo: String,
    val descricao: String,
    val campos: List<CampoOperacao> = emptyList(),
    val executar: suspend Api.(Map<String, String>) -> String,
)

data class SecaoOperacoes(
    val titulo: String,
    val operacoes: List<Operacao>,
)

private fun campo(chave: String, rotulo: String, valor: String = "", secreto: Boolean = false) =
    CampoOperacao(chave, rotulo, valor, secreto)

private fun campoId() = campo("id", "id (UUID)")

private fun camposPaginacao() = listOf(campo("page", "page", "0"), campo("size", "size", "20"))

private fun Map<String, String>.v(chave: String): String = this[chave]?.trim().orEmpty()

private fun Map<String, String>.opcional(chave: String): String? = v(chave).takeIf { it.isNotEmpty() }

private fun Map<String, String>.numero(chave: String, padrao: Int = 0): Int =
    v(chave).toIntOrNull() ?: padrao

private fun Map<String, String>.decimal(chave: String): Double? = v(chave).toDoubleOrNull()

private fun Map<String, String>.sim(chave: String): Boolean = v(chave).equals("true", ignoreCase = true)

private fun formatar(valor: Any?): String = when (valor) {
    null -> "—"
    is List<*> -> if (valor.isEmpty()) "(vazio)" else valor.joinToString("\n\n") { formatar(it) }
    else -> valor.toString()
}

private fun String.resumir(limite: Int = 4_000): String =
    if (length <= limite) this else take(limite) + "\n\n… truncado ($length caracteres)"

object CatalogoOperacoes {
    private val camposAnuncio = listOf(
        campo("titulo", "titulo"),
        campo("preco", "preco", "0.00"),
        campo("categoria", "categoria (ex.: LIVROS)"),
        campo("descricao", "descricao"),
        campo("tipo", "tipo (VENDA/DOACAO)"),
        campo("condicao", "condicao (NOVO/SEMINOVO/USADO)"),
        campo("campus", "campus"),
        campo("localRetirada", "localRetirada"),
        campo("contato", "contato"),
    )

    val secoes: List<SecaoOperacoes> = listOf(
        SecaoOperacoes(
            "Infra",
            listOf(
                Operacao("Health", "GET /healthz · público") { formatar(health()) },
                Operacao("Actuator health", "GET /actuator/health · público") { actuatorHealth().resumir() },
                Operacao("Actuator info", "GET /actuator/info · Bearer") { actuatorInfo().resumir() },
                Operacao("Actuator metrics", "GET /actuator/metrics · ADMIN") { actuatorMetrics().resumir() },
                Operacao("OpenAPI", "GET /v3/api-docs · público") { openapi().resumir() },
            ),
        ),
        SecaoOperacoes(
            "Conta",
            listOf(
                Operacao(
                    "Login", "POST /api/v1/auth/login · salva tokens em memória",
                    listOf(campo("email", "e-mail"), campo("senha", "senha", secreto = true)),
                ) { p ->
                    val token = login(p.v("email"), p.v("senha"))
                    "Tokens salvos em memória.\n${formatar(token)}"
                },
                Operacao(
                    "Renovar token", "POST /api/v1/auth/refresh · rotação de uso único",
                    listOf(campo("refreshToken", "refresh token (opcional se já logado)")),
                ) { p -> formatar(refresh(p.opcional("refreshToken"))) },
                Operacao("Logout", "POST /api/v1/auth/logout · revoga refresh tokens") {
                    logout()
                    "Sessão encerrada no servidor e em memória."
                },
                Operacao(
                    "Cadastro", "POST /api/v1/usuarios/cadastro · e-mail institucional",
                    listOf(
                        campo("nome", "nome"),
                        campo("email", "e-mail institucional"),
                        campo("senha", "senha forte", secreto = true),
                    ),
                ) { p -> formatar(cadastro(p.v("nome"), p.v("email"), p.v("senha"))) },
                Operacao(
                    "Verificar e-mail", "POST /api/v1/usuarios/verificar-email",
                    listOf(campo("token", "token do e-mail")),
                ) { p -> verificarEmail(p.v("token")); "E-mail verificado." },
                Operacao(
                    "Reenviar verificação", "POST /api/v1/usuarios/reenviar-verificacao",
                    listOf(campo("email", "e-mail")),
                ) { p -> reenviarVerificacao(p.v("email")); "Solicitação processada." },
                Operacao(
                    "Recuperar senha", "POST /api/v1/usuarios/recuperar-senha",
                    listOf(campo("email", "e-mail")),
                ) { p -> recuperarSenha(p.v("email")); "Solicitação processada." },
                Operacao(
                    "Redefinir senha", "POST /api/v1/usuarios/redefinir-senha",
                    listOf(campo("token", "token do e-mail"), campo("novaSenha", "nova senha", secreto = true)),
                ) { p -> redefinirSenha(p.v("token"), p.v("novaSenha")); "Senha redefinida." },
            ),
        ),
        SecaoOperacoes(
            "Perfil",
            listOf(
                Operacao("Meu perfil", "GET /api/v1/usuarios/me · Bearer") { formatar(perfil()) },
                Operacao(
                    "Atualizar perfil", "PATCH /api/v1/usuarios/me · contato/avatar em branco limpam o valor",
                    listOf(campo("nome", "nome"), campo("contato", "contato"), campo("avatar", "avatar (/uploads/... ou https://...)")),
                ) { p ->
                    formatar(atualizarPerfil(p.opcional("nome"), p.v("contato"), p.v("avatar")))
                },
                Operacao(
                    "Meus anúncios", "GET /api/v1/usuarios/me/anuncios · Bearer",
                    listOf(campo("status", "status (opcional)"), campo("incluirRemovidos", "incluirRemovidos", "false")) +
                        camposPaginacao(),
                ) { p ->
                    formatar(meusAnuncios(p.opcional("status"), p.sim("incluirRemovidos"), p.numero("page"), p.numero("size", 20)))
                },
            ),
        ),
        SecaoOperacoes(
            "Anúncios",
            listOf(
                Operacao(
                    "Buscar anúncios", "GET /api/v1/anuncios · público, com filtros e ordenação",
                    listOf(
                        campo("q", "q (texto)"), campo("categoria", "categoria"), campo("tipo", "tipo"),
                        campo("condicao", "condicao"), campo("campus", "campus"), campo("status", "status"),
                        campo("precoMin", "precoMin"), campo("precoMax", "precoMax"),
                    ) + camposPaginacao() + listOf(campo("sort", "sort", "criadoEm,desc")),
                ) { p ->
                    formatar(
                        buscarAnuncios(
                            FiltroAnuncio(
                                q = p.opcional("q"), categoria = p.opcional("categoria"),
                                tipo = p.opcional("tipo"), condicao = p.opcional("condicao"),
                                campus = p.opcional("campus"), status = p.opcional("status"),
                                precoMin = p.decimal("precoMin"), precoMax = p.decimal("precoMax"),
                                page = p.numero("page"), size = p.numero("size", 20),
                                sort = p.v("sort").ifBlank { "criadoEm,desc" },
                            ),
                        ),
                    )
                },
                Operacao("Detalhe", "GET /api/v1/anuncios/{id} · público", listOf(campoId())) { p ->
                    formatar(anuncio(p.v("id")))
                },
                Operacao(
                    "Por categoria", "GET /api/v1/anuncios/categoria/{categoria} · público",
                    listOf(campo("categoria", "categoria (ex.: LIVROS)")),
                ) { p -> formatar(anunciosPorCategoria(p.v("categoria"))) },
                Operacao("Criar", "POST /api/v1/anuncios · Bearer", camposAnuncio) { p ->
                    formatar(
                        criarAnuncio(
                            AnuncioRequestDto(
                                titulo = p.v("titulo"), preco = p.decimal("preco") ?: 0.0,
                                categoria = p.v("categoria"), descricao = p.opcional("descricao"),
                                tipo = p.opcional("tipo"), condicao = p.opcional("condicao"),
                                campus = p.opcional("campus"), localRetirada = p.opcional("localRetirada"),
                                contato = p.opcional("contato"),
                            ),
                        ),
                    )
                },
                Operacao("Substituir (PUT)", "PUT /api/v1/anuncios/{id} · dono, somente ATIVO", listOf(campoId()) + camposAnuncio) { p ->
                    formatar(
                        atualizarAnuncio(
                            p.v("id"),
                            AnuncioRequestDto(
                                titulo = p.v("titulo"), preco = p.decimal("preco") ?: 0.0,
                                categoria = p.v("categoria"), descricao = p.opcional("descricao"),
                                tipo = p.opcional("tipo"), condicao = p.opcional("condicao"),
                                campus = p.opcional("campus"), localRetirada = p.opcional("localRetirada"),
                                contato = p.opcional("contato"),
                            ),
                        ),
                    )
                },
                Operacao("Editar parcial (PATCH)", "PATCH /api/v1/anuncios/{id} · dono, somente ATIVO", listOf(campoId()) + camposAnuncio) { p ->
                    formatar(
                        patchAnuncio(
                            p.v("id"),
                            AnuncioPatchDto(
                                titulo = p.opcional("titulo"), preco = p.decimal("preco"),
                                categoria = p.opcional("categoria"), descricao = p.opcional("descricao"),
                                tipo = p.opcional("tipo"), condicao = p.opcional("condicao"),
                                campus = p.opcional("campus"), localRetirada = p.opcional("localRetirada"),
                                contato = p.opcional("contato"),
                            ),
                        ),
                    )
                },
                Operacao("Excluir", "DELETE /api/v1/anuncios/{id} · soft delete", listOf(campoId())) { p ->
                    excluirAnuncio(p.v("id")); "Anúncio removido."
                },
                Operacao(
                    "Enviar imagem de teste", "POST /api/v1/anuncios/{id}/imagens · PNG 1x1",
                    listOf(campoId()),
                ) { p -> formatar(enviarImagem(p.v("id"), "teste.png", PNG_TESTE)) },
                Operacao("Listar imagens", "GET /api/v1/anuncios/{id}/imagens · dono", listOf(campoId())) { p ->
                    formatar(imagens(p.v("id")))
                },
                Operacao(
                    "Definir capa", "PATCH /api/v1/anuncios/{id}/imagens/{imagemId}/capa",
                    listOf(campoId(), campo("imagemId", "imagemId (UUID)")),
                ) { p -> formatar(definirCapa(p.v("id"), p.v("imagemId"))) },
                Operacao(
                    "Remover imagem", "DELETE /api/v1/anuncios/{id}/imagens/{imagemId}",
                    listOf(campoId(), campo("imagemId", "imagemId (UUID)")),
                ) { p -> excluirImagem(p.v("id"), p.v("imagemId")); "Imagem removida." },
            ),
        ),
        SecaoOperacoes(
            "Favoritos",
            listOf(
                Operacao("Favoritar", "POST /api/v1/anuncios/{id}/favoritos", listOf(campoId())) { p ->
                    formatar(favoritar(p.v("id")))
                },
                Operacao("Desfavoritar", "DELETE /api/v1/anuncios/{id}/favoritos", listOf(campoId())) { p ->
                    desfavoritar(p.v("id")); "Favorito removido."
                },
                Operacao("Meus favoritos", "GET /api/v1/usuarios/me/favoritos", camposPaginacao()) { p ->
                    formatar(meusFavoritos(p.numero("page"), p.numero("size", 20)))
                },
            ),
        ),
        SecaoOperacoes(
            "Mensagens",
            listOf(
                Operacao(
                    "Enviar mensagem", "POST /api/v1/anuncios/{id}/mensagens · exige reserva",
                    listOf(campoId(), campo("conteudo", "conteúdo"), campo("destinatarioId", "destinatarioId (opcional)")),
                ) { p -> formatar(enviarMensagem(p.v("id"), p.v("conteudo"), p.opcional("destinatarioId"))) },
                Operacao(
                    "Histórico da conversa", "GET /api/v1/anuncios/{id}/mensagens",
                    listOf(campoId(), campo("compradorId", "compradorId (opcional)")),
                ) { p -> formatar(mensagens(p.v("id"), p.opcional("compradorId"))) },
                Operacao("Conversas", "GET /api/v1/mensagens/conversas") { formatar(conversas()) },
                Operacao("Marcar como lida", "PATCH /api/v1/mensagens/{id}/lida", listOf(campoId())) { p ->
                    formatar(marcarMensagemLida(p.v("id")))
                },
            ),
        ),
        SecaoOperacoes(
            "Negociação",
            listOf(
                Operacao("Reservar", "POST /api/v1/anuncios/{id}/reserva", listOf(campoId())) { p ->
                    formatar(reservar(p.v("id")))
                },
                Operacao("Ver reserva", "GET /api/v1/anuncios/{id}/reserva", listOf(campoId())) { p ->
                    formatar(reserva(p.v("id")))
                },
                Operacao("Minhas reservas", "GET /api/v1/usuarios/me/reservas", camposPaginacao()) { p ->
                    formatar(minhasReservas(p.numero("page"), p.numero("size", 20)))
                },
                Operacao("Cancelar reserva", "DELETE /api/v1/anuncios/{id}/reserva", listOf(campoId())) { p ->
                    formatar(cancelarReserva(p.v("id")))
                },
                Operacao("Concluir", "POST /api/v1/anuncios/{id}/conclusao · vendedor", listOf(campoId())) { p ->
                    formatar(concluir(p.v("id")))
                },
                Operacao(
                    "Avaliar vendedor", "POST /api/v1/anuncios/{id}/avaliacoes · nota 1..5",
                    listOf(campoId(), campo("nota", "nota (1..5)", "5"), campo("comentario", "comentário")),
                ) { p -> formatar(avaliar(p.v("id"), p.numero("nota", 5), p.opcional("comentario"))) },
                Operacao(
                    "Avaliações do usuário", "GET /api/v1/usuarios/{id}/avaliacoes",
                    listOf(campo("id", "id do vendedor (UUID)")),
                ) { p -> formatar(avaliacoes(p.v("id"))) },
            ),
        ),
        SecaoOperacoes(
            "Denúncias",
            listOf(
                Operacao(
                    "Denunciar anúncio", "POST /api/v1/anuncios/{id}/denuncias",
                    listOf(
                        campoId(),
                        campo("motivo", "motivo (FRAUDE/SPAM/PRODUTO_PROIBIDO/DUPLICADO/OFENSA/OUTROS)"),
                        campo("descricao", "descrição"),
                    ),
                ) { p -> formatar(denunciar(p.v("id"), p.v("motivo"), p.opcional("descricao"))) },
                Operacao("Minhas denúncias", "GET /api/v1/usuarios/me/denuncias", camposPaginacao()) { p ->
                    formatar(minhasDenuncias(p.numero("page"), p.numero("size", 20)))
                },
                Operacao("Detalhe da denúncia", "GET /api/v1/usuarios/me/denuncias/{id}", listOf(campoId())) { p ->
                    formatar(denuncia(p.v("id")))
                },
            ),
        ),
        SecaoOperacoes(
            "Notificações",
            listOf(
                Operacao("Listar", "GET /api/v1/notificacoes", camposPaginacao()) { p ->
                    formatar(notificacoes(p.numero("page"), p.numero("size", 20)))
                },
                Operacao("Não lidas", "GET /api/v1/notificacoes/nao-lidas") { formatar(notificacoesNaoLidas()) },
                Operacao("Marcar como lida", "PATCH /api/v1/notificacoes/{id}/lida", listOf(campoId())) { p ->
                    formatar(marcarNotificacaoLida(p.v("id")))
                },
                Operacao(
                    "Registrar dispositivo", "POST /api/v1/notificacoes/dispositivo · token FCM",
                    listOf(campo("token", "token FCM")),
                ) { p -> registrarDispositivo(p.v("token")); "Dispositivo registrado." },
                Operacao(
                    "Remover dispositivo", "DELETE /api/v1/notificacoes/dispositivo · token FCM",
                    listOf(campo("token", "token FCM")),
                ) { p -> removerDispositivo(p.v("token")); "Dispositivo removido." },
            ),
        ),
        SecaoOperacoes(
            "Admin",
            listOf(
                Operacao(
                    "Moderar anúncio", "PATCH /api/v1/admin/anuncios/{id}/moderacao · ADMIN",
                    listOf(campoId(), campo("moderado", "moderado (true/false)", "true")),
                ) { p -> formatar(moderarAnuncio(p.v("id"), p.sim("moderado"))) },
                Operacao("Remover anúncio", "DELETE /api/v1/admin/anuncios/{id} · ADMIN", listOf(campoId())) { p ->
                    adminRemoverAnuncio(p.v("id")); "Anúncio removido por moderação."
                },
                Operacao(
                    "Listar denúncias", "GET /api/v1/admin/denuncias · ADMIN",
                    listOf(campo("status", "status (opcional)")) + camposPaginacao(),
                ) { p -> formatar(adminDenuncias(p.opcional("status"), p.numero("page"), p.numero("size", 20))) },
                Operacao(
                    "Resolver denúncia", "POST /api/v1/admin/denuncias/{id}/resolucao · ADMIN",
                    listOf(
                        campoId(), campo("status", "status (RESOLVIDA/REJEITADA)", "RESOLVIDA"),
                        campo("removerAnuncio", "removerAnuncio (true/false)", "false"),
                    ),
                ) { p -> formatar(resolverDenuncia(p.v("id"), p.v("status"), p.sim("removerAnuncio"))) },
            ),
        ),
    )
}
