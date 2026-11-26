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
    )
}
