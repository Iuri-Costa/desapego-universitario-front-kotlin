package com.marketplace.desapego.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.Headers
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object ApiConfig {
    const val DEFAULT_BASE_URL = "https://desapego-universitario-be.onrender.com"
}

@Serializable
data class HealthDto(
    val status: String = "",
)

@Serializable
data class LoginRequest(
    val email: String,
    val senha: String,
)

@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

@Serializable
data class TokenResponseDto(
    val accessToken: String = "",
    val refreshToken: String = "",
    val tipo: String = "Bearer",
    val expiresIn: Long = 0,
)

@Serializable
data class ImagemDto(
    val id: String = "",
    val url: String = "",
    val ordem: Int = 0,
    val capa: Boolean = false,
)

@Serializable
data class AnuncioDto(
    val id: String = "",
    val titulo: String = "",
    val preco: Double? = null,
    val descricao: String? = null,
    val imagem: String? = null,
    val categoria: String = "",
    val contato: String? = null,
    val tipo: String = "",
    val condicao: String = "",
    val status: String = "",
    val campus: String = "",
    val localRetirada: String? = null,
    val criadoEm: String = "",
    val imagens: List<ImagemDto> = emptyList(),
)

@Serializable
data class PaginadoDto<T : Any>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
)

class Api(
    baseUrl: String? = null,
) {
    val baseUrl: String = (baseUrl ?: apiBaseUrlOverride() ?: ApiConfig.DEFAULT_BASE_URL)
        .trim()
        .trimEnd('/')

    private var accessToken: String? = null
    private var refreshToken: String? = null

    val logado: Boolean get() = accessToken != null

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                },
            )
        }
    }

    suspend fun health(): HealthDto = client.get("$baseUrl/healthz").body()

    suspend fun listarAnuncios(): List<AnuncioDto> {
        val resposta: PaginadoDto<AnuncioDto> =
            client.get("$baseUrl/api/v1/anuncios?page=0&size=20").body()
        return resposta.content
    }

    suspend fun login(email: String, senha: String): TokenResponseDto {
        val resposta: TokenResponseDto = client.post("$baseUrl/api/v1/auth/login") {
            setBody(LoginRequest(email.trim(), senha))
        }.body()
        salvarTokens(resposta)
        return resposta
    }

    suspend fun refresh(): TokenResponseDto {
        val token = refreshToken ?: error("Faça login antes de atualizar o token.")
        val resposta: TokenResponseDto = client.post("$baseUrl/api/v1/auth/refresh") {
            setBody(RefreshRequest(token))
        }.body()
        salvarTokens(resposta)
        return resposta
    }

    fun logout() {
        accessToken = null
        refreshToken = null
    }

    suspend fun meusAnuncios(): List<AnuncioDto> {
        val resposta: PaginadoDto<AnuncioDto> = client.get(
            "$baseUrl/api/v1/usuarios/me/anuncios?page=0&size=20",
        ) {
            autorizar()
        }.body()
        return resposta.content
    }

    suspend fun enviarImagem(
        anuncioId: String,
        nomeArquivo: String,
        conteudo: ByteArray,
        contentType: String = "image/png",
    ): List<ImagemDto> = client.submitFormWithBinaryData(
        url = "$baseUrl/api/v1/anuncios/${anuncioId.trim()}/imagens",
        formData = formData {
            append("imagens", conteudo, Headers.build {
                append(HttpHeaders.ContentType, contentType)
                append(HttpHeaders.ContentDisposition, "filename=\"$nomeArquivo\"")
            })
        },
    ) {
        autorizar()
    }.body()

    private fun HttpRequestBuilder.autorizar() {
        accessToken?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    private fun salvarTokens(resposta: TokenResponseDto) {
        accessToken = resposta.accessToken.takeIf { it.isNotBlank() }
        refreshToken = resposta.refreshToken.takeIf { it.isNotBlank() }
    }

    fun fechar() = client.close()
}
