package com.marketplace.desapego.shared

import kotlinx.serialization.Serializable

/** Contrato da API: versionamento na URL, conforme docs/VERSIONAMENTO.md do backend. */
object ApiConfig {
    const val DEFAULT_BASE_URL = "https://desapego-universitario-be.onrender.com"
    const val API_VERSION = "v1"
    const val API_PREFIX = "/api/$API_VERSION"
}

/** Valores canônicos dos enums. Enviados em maiúsculas; recebidos como String para tolerar valores novos. */
object EnumsApi {
    val CATEGORIAS = listOf("LIVROS", "ELETRONICOS", "ENGENHARIA", "COMPUTACAO", "MOVEIS", "VESTUARIO", "PAPELARIA", "OUTROS")
    val TIPOS = listOf("VENDA", "DOACAO")
    val CONDICOES = listOf("NOVO", "SEMINOVO", "USADO")
    val STATUS_ANUNCIO = listOf("ATIVO", "RESERVADO", "VENDIDO", "DOADO", "REMOVIDO")
    val STATUS_RESERVA = listOf("ATIVA", "CANCELADA", "CONCLUIDA", "EXPIRADA")
    val STATUS_DENUNCIA = listOf("PENDENTE", "RESOLVIDA", "REJEITADA")
    val MOTIVOS_DENUNCIA = listOf("FRAUDE", "SPAM", "PRODUTO_PROIBIDO", "DUPLICADO", "OFENSA", "OUTROS")
    val CAMPOS_ORDENACAO = listOf("titulo", "preco", "categoria", "condicao", "tipo", "status", "campus", "criadoEm", "atualizadoEm")
}

@Serializable
data class ErroCampoDto(
    val campo: String = "",
    val mensagem: String = "",
)

@Serializable
data class ErroResponseDto(
    val timestamp: String = "",
    val status: Int = 0,
    val codigo: String = "",
    val mensagem: String = "",
    val caminho: String = "",
    val correlationId: String = "",
    val erros: List<ErroCampoDto> = emptyList(),
)

class ApiException(val erro: ErroResponseDto) : Exception(
    buildString {
        append(erro.codigo.ifBlank { "ERRO" })
        if (erro.status != 0) append(" (").append(erro.status).append(')')
        if (erro.mensagem.isNotBlank()) append(": ").append(erro.mensagem)
        if (erro.correlationId.isNotBlank()) append(" · ").append(erro.correlationId)
        if (erro.erros.isNotEmpty()) append(" · ").append(
            erro.erros.joinToString("; ") { "${it.campo}: ${it.mensagem}" },
        )
    },
)

@Serializable
data class HealthDto(
    val status: String = "",
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val senha: String,
)

@Serializable
data class RefreshRequestDto(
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
data class CadastroDto(
    val nome: String,
    val email: String,
    val senha: String,
)

@Serializable
data class TokenEmailDto(
    val token: String,
)

@Serializable
data class EmailDto(
    val email: String,
)

@Serializable
data class RedefinirSenhaDto(
    val token: String,
    val novaSenha: String,
)

@Serializable
data class MensagemSimplesDto(
    val mensagem: String = "",
)

@Serializable
data class PerfilDto(
    val id: String = "",
    val nome: String = "",
    val email: String = "",
    val role: String = "",
    val emailVerificado: Boolean = false,
    val criadoEm: String = "",
    val totalAnuncios: Long = 0,
    val anunciosAtivos: Long = 0,
    val favoritos: Long = 0,
    val contato: String? = null,
    val avatar: String? = null,
)

@Serializable
data class AtualizarPerfilDto(
    val nome: String? = null,
    val contato: String? = null,
    val avatar: String? = null,
)

@Serializable
data class PaginadoDto<T : Any>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val first: Boolean = false,
    val last: Boolean = false,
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
    val moderado: Boolean = false,
    val tipo: String = "",
    val condicao: String = "",
    val status: String = "",
    val campus: String = "",
    val localRetirada: String? = null,
    val criadoEm: String = "",
    val atualizadoEm: String = "",
    val imagens: List<ImagemDto> = emptyList(),
)

@Serializable
data class AnuncioRequestDto(
    val titulo: String,
    val preco: Double,
    val categoria: String,
    val descricao: String? = null,
    val contato: String? = null,
    val tipo: String? = null,
    val condicao: String? = null,
    val campus: String? = null,
    val localRetirada: String? = null,
)

@Serializable
data class AnuncioPatchDto(
    val titulo: String? = null,
    val preco: Double? = null,
    val categoria: String? = null,
    val descricao: String? = null,
    val contato: String? = null,
    val tipo: String? = null,
    val condicao: String? = null,
    val campus: String? = null,
    val localRetirada: String? = null,
)

@Serializable
data class FavoritoDto(
    val anuncioId: String = "",
    val favorito: Boolean = false,
)

@Serializable
data class MensagemRequestDto(
    val conteudo: String,
    val destinatarioId: String? = null,
)

@Serializable
data class MensagemDto(
    val id: String = "",
    val anuncioId: String = "",
    val remetenteId: String = "",
    val remetenteNome: String = "",
    val destinatarioId: String = "",
    val conteudo: String = "",
    val criadoEm: String = "",
    val lidaEm: String? = null,
)

@Serializable
data class ConversaDto(
    val anuncioId: String = "",
    val anuncioTitulo: String = "",
    val anuncioStatus: String = "",
    val compradorId: String = "",
    val vendedorId: String? = null,
    val outroUsuarioId: String = "",
    val outroUsuarioNome: String = "",
    val ultimaMensagem: String = "",
    val ultimaMensagemEm: String = "",
    val mensagensNaoLidas: Long = 0,
)

@Serializable
data class ReservaDto(
    val id: String = "",
    val anuncioId: String = "",
    val anuncioTitulo: String = "",
    val anuncioStatus: String = "",
    val compradorId: String = "",
    val compradorNome: String = "",
    val vendedorId: String? = null,
    val status: String = "",
    val criadoEm: String = "",
    val canceladaEm: String? = null,
    val concluidaEm: String? = null,
    val expiradaEm: String? = null,
)

@Serializable
data class AvaliacaoRequestDto(
    val nota: Int,
    val comentario: String? = null,
)

@Serializable
data class AvaliacaoDto(
    val id: String = "",
    val anuncioId: String = "",
    val vendedorId: String = "",
    val avaliadorId: String = "",
    val nota: Int = 0,
    val comentario: String? = null,
    val criadoEm: String = "",
)

@Serializable
data class AvaliacoesDto(
    val media: Double = 0.0,
    val total: Long = 0,
    val avaliacoes: List<AvaliacaoDto> = emptyList(),
)

@Serializable
data class DenunciaRequestDto(
    val motivo: String,
    val descricao: String? = null,
)

@Serializable
data class DenunciaDto(
    val id: String = "",
    val anuncioId: String = "",
    val denuncianteId: String = "",
    val motivo: String = "",
    val descricao: String? = null,
    val status: String = "",
    val resolvidaEm: String? = null,
    val criadoEm: String = "",
)

@Serializable
data class ResolucaoDenunciaDto(
    val status: String,
    val removerAnuncio: Boolean? = null,
)

@Serializable
data class ModeracaoDto(
    val moderado: Boolean,
)

@Serializable
data class NotificacaoDto(
    val id: String = "",
    val titulo: String = "",
    val mensagem: String = "",
    val tipo: String = "",
    val referenciaId: String = "",
    val criadoEm: String = "",
    val lidaEm: String? = null,
)

@Serializable
data class ContadorDto(
    val total: Long = 0,
)

@Serializable
data class DispositivoDto(
    val token: String,
)
