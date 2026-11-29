package com.marketplace.desapego.shared

import kotlinx.browser.document
import kotlinx.browser.window
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

actual fun platformName(): String = "Web (Wasm)"

actual val appVersion: String =
    document.querySelector("meta[name='desapego-app-version']")
        ?.getAttribute("content")
        ?.takeIf { it.isNotBlank() }
        ?: "1.1.0"

private fun absoluta(url: String): String =
    if (url.startsWith("/")) "${window.location.origin}$url" else url

actual fun apiBaseUrlOverride(): String? {
    val daMeta = document.querySelector("meta[name='desapego-api-url']")
        ?.getAttribute("content")
        ?.takeIf { it.isNotBlank() }
        ?.let(::absoluta)

    val daQuery = window.location.search
        .trimStart('?')
        .split('&')
        .firstNotNullOfOrNull { parametro ->
            val partes = parametro.split('=', limit = 2)
            if (partes.size == 2 && partes[0] == "api") partes[1].takeIf { it.isNotBlank() } else null
        }
        ?.let(::absoluta)

    return daQuery ?: daMeta
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun abrirSeletor(callback: (JsAny?) -> Unit): Unit = js(
    """
{
    const entrada = document.createElement('input');
    entrada.type = 'file';
    entrada.accept = 'image/*';
    entrada.onchange = () => callback(entrada.files && entrada.files[0] || null);
    entrada.click();
}
""",
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun lerArquivo(arquivo: JsAny, callback: (String, String, String) -> Unit): Unit = js(
    """
{
    const leitor = new FileReader();
    leitor.onload = () => callback(
        arquivo.name,
        arquivo.type || 'image/png',
        Array.from(new Uint8Array(leitor.result)).join(',')
    );
    leitor.readAsArrayBuffer(arquivo);
}
""",
)

@OptIn(ExperimentalWasmJsInterop::class)
actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) {
    abrirSeletor { arquivo ->
        if (arquivo == null) {
            aoSelecionar(null)
        } else {
            lerArquivo(arquivo) { nome, tipo, bytes ->
                val conteudo = bytes
                    .split(',')
                    .filter { it.isNotBlank() }
                    .map { it.toInt().toByte() }
                    .toByteArray()
                aoSelecionar(ArquivoFoto(nome, conteudo, tipo))
            }
        }
    }
}
