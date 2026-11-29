package com.marketplace.desapego.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/** Filtros de `GET /api/v1/anuncios`.Valores em branco são ignorados. */
data class FiltroAnuncio(
    val q: String? = null,
    val categoria: String? = null,
    val tipo: String? = null,
    val precoMin: Double? = null,
    val precoMax: Double? = null,
    val condicao: String? = null,
    val campus: String? = null,
    val status: String? = null,
    val page: Int = 0,
    val size: Int = 20,
    val sort: String = "criadoEm,desc",
)

/**
 * Cliente Ktor da API v1. Toda chamada de negócio usa o prefixo [ApiConfig.API_PREFIX];
 * rotas de infraestrutura (health, actuator e OpenAPI) não são versionadas.
 */
class Api(
    baseUrl: String? = null,
) {
    val baseUrl: String = (baseUrl ?: apiBaseUrlOverride() ?: ApiConfig.DEFAULT_BASE_URL)
        .trim()
        .trimEnd('/')

    private var accessToken: String? = null
    private var refreshToken: String? = null
    private val mutexRenovacao = Mutex()
    private var versaoToken = 0

    init {
        carregarTokensSalvos()?.let { salvos ->
            accessToken = salvos.accessToken.takeIf { it.isNotBlank() }
            refreshToken = salvos.refreshToken.takeIf { it.isNotBlank() }
        }
    }

    val logado: Boolean get() = accessToken != null
    val tokenResumo: String get() = resumo(accessToken)
    val refreshResumo: String get() = resumo(refreshToken)

    private val formatoJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        coerceInputValues = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(formatoJson)
        }
    }

    private fun v1(caminho: String): String = "$baseUrl${ApiConfig.API_PREFIX}$caminho"

    private fun infra(caminho: String): String = "$baseUrl$caminho"

    private fun resumo(token: String?): String = token?.let {
        if (it.length > 18) "${it.take(10)}…${it.takeLast(8)}" else it
    } ?: "—"

    private fun HttpRequestBuilder.autorizar() {
        accessToken?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    private fun HttpRequestBuilder.param(nome: String, valor: String?) {
        if (!valor.isNullOrBlank()) parameter(nome, valor)
    }

    private fun HttpRequestBuilder.param(nome: String, valor: Int?) {
        if (valor != null) parameter(nome, valor)
    }

    private fun HttpRequestBuilder.param(nome: String, valor: Double?) {
        if (valor != null) parameter(nome, valor)
    }

    private inline fun <reified T> HttpRequestBuilder.corpoJson(corpo: T) {
        contentType(ContentType.Application.Json)
        setBody(corpo)
    }

    private suspend fun enviar(
        url: String,
        metodo: HttpMethod,
        autorizado: Boolean,
        configurar: HttpRequestBuilder.() -> Unit,
    ): HttpResponse = client.request(url) {
        this.method = metodo
        if (autorizado) autorizar()
        configurar()
    }

    /**
     * Renova o par de tokens uma única vez, mesmo se várias requisições receberem 401 ao mesmo tempo.
     * O refresh é de uso único no backend: reutilizá-lo revogaria toda a família de tokens.
     */
    private suspend fun renovarAccessToken(): Boolean {
        if (refreshToken == null) return false
        return mutexRenovacao.withLock {
            if (refreshToken == null) return@withLock false
            try {
                refresh()
                true
            } catch (_: Exception) {
                logoutLocal()
                false
            }
        }
    }

    /** Executa a requisição e renova o access token uma vez em caso de 401. */
    private suspend fun executar(
        url: String,
        metodo: HttpMethod,
        autorizado: Boolean = true,
        renovar: Boolean = true,
        configurar: HttpRequestBuilder.() -> Unit = {},
    ): HttpResponse {
        val versaoInicial = versaoToken
        var resposta = enviar(url, metodo, autorizado, configurar)
        if (renovar && autorizado && resposta.status == HttpStatusCode.Unauthorized && refreshToken != null) {
            if (versaoToken == versaoInicial) renovarAccessToken()
            resposta = enviar(url, metodo, autorizado, configurar)
        }
        return resposta
    }

    private suspend fun erro(resposta: HttpResponse): ApiException {
        val texto = try {
            resposta.body<String>()
        } catch (_: Exception) {
            ""
        }
        val dto = try {
            formatoJson.decodeFromString<ErroResponseDto>(texto)
        } catch (_: Exception) {
            ErroResponseDto(
                status = resposta.status.value,
                mensagem = texto.takeIf { it.isNotBlank() } ?: resposta.status.description,
            )
        }
        return ApiException(dto)
    }

    private suspend inline fun <reified T> chamarJson(
        url: String,
        metodo: HttpMethod,
        autorizado: Boolean = true,
        renovar: Boolean = true,
        crossinline configurar: HttpRequestBuilder.() -> Unit = {},
    ): T {
        val resposta = executar(url, metodo, autorizado, renovar) { configurar() }
        if (!resposta.status.isSuccess()) throw erro(resposta)
        return resposta.body()
    }

    private suspend fun chamarTexto(
        url: String,
        metodo: HttpMethod,
        autorizado: Boolean = true,
    ): String {
        val resposta = executar(url, metodo, autorizado)
        if (!resposta.status.isSuccess()) throw erro(resposta)
        return resposta.body()
    }

    private suspend fun chamarVazio(
        url: String,
        metodo: HttpMethod,
        autorizado: Boolean = true,
        renovar: Boolean = true,
        configurar: HttpRequestBuilder.() -> Unit = {},
    ) {
        val resposta = executar(url, metodo, autorizado, renovar, configurar)
        if (!resposta.status.isSuccess()) throw erro(resposta)
    }

    private fun salvarTokens(resposta: TokenResponseDto) {
        accessToken = resposta.accessToken.takeIf { it.isNotBlank() }
        refreshToken = resposta.refreshToken.takeIf { it.isNotBlank() }
        versaoToken++
        persistirTokensSalvos(accessToken, refreshToken)
    }

    private fun logoutLocal() {
        accessToken = null
        refreshToken = null
        versaoToken++
        persistirTokensSalvos(null, null)
    }


    suspend fun health(): HealthDto = chamarJson(infra("/healthz"), HttpMethod.Get, autorizado = false)

    suspend fun actuatorHealth(): String = chamarTexto(infra("/actuator/health"), HttpMethod.Get, autorizado = false)

    /** Exige Bearer. */
    suspend fun actuatorInfo(): String = chamarTexto(infra("/actuator/info"), HttpMethod.Get)

    /** Exige Bearer de ADMIN. */
    suspend fun actuatorMetrics(): String = chamarTexto(infra("/actuator/metrics"), HttpMethod.Get)

    suspend fun openapi(): String = chamarTexto(infra("/v3/api-docs"), HttpMethod.Get, autorizado = false)


    suspend fun login(email: String, senha: String): TokenResponseDto {
        val resposta: TokenResponseDto = chamarJson(
            v1("/auth/login"), HttpMethod.Post, autorizado = false, renovar = false,
        ) { corpoJson(LoginRequestDto(email.trim(), senha)) }
        salvarTokens(resposta)
        return resposta
    }

    /** Rotação de uso único. Com [token] explícito, renova mesmo sem refresh em memória. */
    suspend fun refresh(token: String? = null): TokenResponseDto {
        val atual = token?.takeIf { it.isNotBlank() }
            ?: refreshToken
            ?: error("Informe o refresh token ou faça login antes.")
        val resposta: TokenResponseDto = chamarJson(
            v1("/auth/refresh"), HttpMethod.Post, autorizado = false, renovar = false,
        ) { corpoJson(RefreshRequestDto(atual)) }
        salvarTokens(resposta)
        return resposta
    }

    suspend fun logout() {
        try {
            chamarVazio(v1("/auth/logout"), HttpMethod.Post, renovar = false)
        } finally {
            logoutLocal()
        }
    }

    suspend fun cadastro(nome: String, email: String, senha: String): MensagemSimplesDto = chamarJson(
        v1("/usuarios/cadastro"), HttpMethod.Post, autorizado = false,
    ) { corpoJson(CadastroDto(nome.trim(), email.trim(), senha)) }

    suspend fun verificarEmail(token: String) = chamarVazio(
        v1("/usuarios/verificar-email"), HttpMethod.Post, autorizado = false,
    ) { corpoJson(TokenEmailDto(token.trim())) }

    suspend fun reenviarVerificacao(email: String) = chamarVazio(
        v1("/usuarios/reenviar-verificacao"), HttpMethod.Post, autorizado = false,
    ) { corpoJson(EmailDto(email.trim())) }

    suspend fun recuperarSenha(email: String) = chamarVazio(
        v1("/usuarios/recuperar-senha"), HttpMethod.Post, autorizado = false,
    ) { corpoJson(EmailDto(email.trim())) }

    suspend fun redefinirSenha(token: String, novaSenha: String) = chamarVazio(
        v1("/usuarios/redefinir-senha"), HttpMethod.Post, autorizado = false,
    ) { corpoJson(RedefinirSenhaDto(token.trim(), novaSenha)) }


    suspend fun perfil(): PerfilDto = chamarJson(v1("/usuarios/me"), HttpMethod.Get)

    suspend fun atualizarPerfil(
        nome: String? = null,
        contato: String? = null,
        avatar: String? = null,
    ): PerfilDto = chamarJson(v1("/usuarios/me"), HttpMethod.Patch) {
        corpoJson(AtualizarPerfilDto(nome, contato, avatar))
    }

    suspend fun meusAnuncios(
        status: String? = null,
        incluirRemovidos: Boolean = false,
        page: Int = 0,
        size: Int = 20,
    ): PaginadoDto<AnuncioDto> = chamarJson(v1("/usuarios/me/anuncios"), HttpMethod.Get) {
        param("status", status)
        parameter("incluirRemovidos", incluirRemovidos)
        param("page", page)
        param("size", size)
    }


    suspend fun criarAnuncio(dto: AnuncioRequestDto): AnuncioDto = chamarJson(
        v1("/anuncios"), HttpMethod.Post,
    ) { corpoJson(dto) }

    suspend fun buscarAnuncios(filtro: FiltroAnuncio = FiltroAnuncio()): PaginadoDto<AnuncioDto> =
        chamarJson(v1("/anuncios"), HttpMethod.Get, autorizado = false) {
            param("q", filtro.q)
            param("categoria", filtro.categoria)
            param("tipo", filtro.tipo)
            param("precoMin", filtro.precoMin)
            param("precoMax", filtro.precoMax)
            param("condicao", filtro.condicao)
            param("campus", filtro.campus)
            param("status", filtro.status)
            param("page", filtro.page)
            param("size", filtro.size)
            param("sort", filtro.sort)
        }

    suspend fun anuncio(id: String): AnuncioDto =
        chamarJson(v1("/anuncios/${id.trim()}"), HttpMethod.Get, autorizado = false)

    suspend fun anunciosPorCategoria(categoria: String): List<AnuncioDto> =
        chamarJson(v1("/anuncios/categoria/${categoria.trim()}"), HttpMethod.Get, autorizado = false)

    suspend fun atualizarAnuncio(id: String, dto: AnuncioRequestDto): AnuncioDto = chamarJson(
        v1("/anuncios/${id.trim()}"), HttpMethod.Put,
    ) { corpoJson(dto) }

    suspend fun patchAnuncio(id: String, dto: AnuncioPatchDto): AnuncioDto = chamarJson(
        v1("/anuncios/${id.trim()}"), HttpMethod.Patch,
    ) { corpoJson(dto) }

    suspend fun excluirAnuncio(id: String) =
        chamarVazio(v1("/anuncios/${id.trim()}"), HttpMethod.Delete)

    private suspend fun enviarImagemUmaTentativa(
        anuncioId: String,
        nomeArquivo: String,
        conteudo: ByteArray,
        contentTypeImagem: String,
    ): HttpResponse = client.submitFormWithBinaryData(
        url = v1("/anuncios/${anuncioId.trim()}/imagens"),
        formData = formData {
            append("imagens", conteudo, Headers.build {
                append(HttpHeaders.ContentType, contentTypeImagem)
                append(HttpHeaders.ContentDisposition, "filename=\"$nomeArquivo\"")
            })
        },
    ) {
        autorizar()
    }

    suspend fun enviarImagem(
        anuncioId: String,
        nomeArquivo: String,
        conteudo: ByteArray,
        contentTypeImagem: String = "image/png",
    ): List<ImagemDto> {
        val versaoInicial = versaoToken
        var resposta = enviarImagemUmaTentativa(anuncioId, nomeArquivo, conteudo, contentTypeImagem)
        if (resposta.status == HttpStatusCode.Unauthorized && refreshToken != null) {
            if (versaoToken == versaoInicial) renovarAccessToken()
            resposta = enviarImagemUmaTentativa(anuncioId, nomeArquivo, conteudo, contentTypeImagem)
        }
        if (!resposta.status.isSuccess()) throw erro(resposta)
        return resposta.body()
    }

    suspend fun imagens(anuncioId: String): List<ImagemDto> =
        chamarJson(v1("/anuncios/${anuncioId.trim()}/imagens"), HttpMethod.Get)

    suspend fun definirCapa(anuncioId: String, imagemId: String): List<ImagemDto> = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/imagens/${imagemId.trim()}/capa"), HttpMethod.Patch,
    )

    suspend fun excluirImagem(anuncioId: String, imagemId: String) = chamarVazio(
        v1("/anuncios/${anuncioId.trim()}/imagens/${imagemId.trim()}"), HttpMethod.Delete,
    )


    suspend fun favoritar(anuncioId: String): FavoritoDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/favoritos"), HttpMethod.Post,
    )

    suspend fun desfavoritar(anuncioId: String) = chamarVazio(
        v1("/anuncios/${anuncioId.trim()}/favoritos"), HttpMethod.Delete,
    )

    suspend fun meusFavoritos(page: Int = 0, size: Int = 20): PaginadoDto<AnuncioDto> =
        chamarJson(v1("/usuarios/me/favoritos"), HttpMethod.Get) {
            param("page", page)
            param("size", size)
        }


    suspend fun enviarMensagem(
        anuncioId: String,
        conteudo: String,
        destinatarioId: String? = null,
    ): MensagemDto = chamarJson(v1("/anuncios/${anuncioId.trim()}/mensagens"), HttpMethod.Post) {
        corpoJson(MensagemRequestDto(conteudo, destinatarioId?.takeIf { it.isNotBlank() }))
    }

    suspend fun mensagens(anuncioId: String, compradorId: String? = null): List<MensagemDto> =
        chamarJson(v1("/anuncios/${anuncioId.trim()}/mensagens"), HttpMethod.Get) {
            param("compradorId", compradorId)
        }

    suspend fun conversas(): List<ConversaDto> = chamarJson(v1("/mensagens/conversas"), HttpMethod.Get)

    suspend fun marcarMensagemLida(id: String): MensagemDto = chamarJson(
        v1("/mensagens/${id.trim()}/lida"), HttpMethod.Patch,
    )


    suspend fun reservar(anuncioId: String): AnuncioDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/reserva"), HttpMethod.Post,
    )

    suspend fun reserva(anuncioId: String): ReservaDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/reserva"), HttpMethod.Get,
    )

    suspend fun minhasReservas(page: Int = 0, size: Int = 20): PaginadoDto<ReservaDto> =
        chamarJson(v1("/usuarios/me/reservas"), HttpMethod.Get) {
            param("page", page)
            param("size", size)
        }

    suspend fun cancelarReserva(anuncioId: String): AnuncioDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/reserva"), HttpMethod.Delete,
    )

    suspend fun concluir(anuncioId: String): AnuncioDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/conclusao"), HttpMethod.Post,
    )

    suspend fun avaliar(anuncioId: String, nota: Int, comentario: String? = null): AvaliacaoDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/avaliacoes"), HttpMethod.Post,
    ) { corpoJson(AvaliacaoRequestDto(nota, comentario?.takeIf { it.isNotBlank() })) }

    suspend fun avaliacoes(usuarioId: String): AvaliacoesDto = chamarJson(
        v1("/usuarios/${usuarioId.trim()}/avaliacoes"), HttpMethod.Get,
    )


    suspend fun denunciar(anuncioId: String, motivo: String, descricao: String? = null): DenunciaDto = chamarJson(
        v1("/anuncios/${anuncioId.trim()}/denuncias"), HttpMethod.Post,
    ) { corpoJson(DenunciaRequestDto(motivo.trim().uppercase(), descricao?.takeIf { it.isNotBlank() })) }

    suspend fun minhasDenuncias(page: Int = 0, size: Int = 20): PaginadoDto<DenunciaDto> =
        chamarJson(v1("/usuarios/me/denuncias"), HttpMethod.Get) {
            param("page", page)
            param("size", size)
        }

    suspend fun denuncia(id: String): DenunciaDto = chamarJson(
        v1("/usuarios/me/denuncias/${id.trim()}"), HttpMethod.Get,
    )


    suspend fun notificacoes(page: Int = 0, size: Int = 20): PaginadoDto<NotificacaoDto> =
        chamarJson(v1("/notificacoes"), HttpMethod.Get) {
            param("page", page)
            param("size", size)
        }

    suspend fun notificacoesNaoLidas(): ContadorDto =
        chamarJson(v1("/notificacoes/nao-lidas"), HttpMethod.Get)

    suspend fun marcarNotificacaoLida(id: String): NotificacaoDto = chamarJson(
        v1("/notificacoes/${id.trim()}/lida"), HttpMethod.Patch,
    )

    suspend fun registrarDispositivo(token: String) = chamarVazio(
        v1("/notificacoes/dispositivo"), HttpMethod.Post,
    ) { corpoJson(DispositivoDto(token.trim())) }

    suspend fun removerDispositivo(token: String) = chamarVazio(
        v1("/notificacoes/dispositivo"), HttpMethod.Delete,
    ) { corpoJson(DispositivoDto(token.trim())) }


    suspend fun moderarAnuncio(id: String, moderado: Boolean): AnuncioDto = chamarJson(
        v1("/admin/anuncios/${id.trim()}/moderacao"), HttpMethod.Patch,
    ) { corpoJson(ModeracaoDto(moderado)) }

    suspend fun adminRemoverAnuncio(id: String) = chamarVazio(
        v1("/admin/anuncios/${id.trim()}"), HttpMethod.Delete,
    )

    suspend fun adminDenuncias(
        status: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): PaginadoDto<DenunciaDto> = chamarJson(v1("/admin/denuncias"), HttpMethod.Get) {
        param("status", status)
        param("page", page)
        param("size", size)
    }

    suspend fun resolverDenuncia(id: String, status: String, removerAnuncio: Boolean = false): DenunciaDto =
        chamarJson(v1("/admin/denuncias/${id.trim()}/resolucao"), HttpMethod.Post) {
            corpoJson(ResolucaoDenunciaDto(status.trim().uppercase(), removerAnuncio))
        }

    fun fechar() = client.close()
}
