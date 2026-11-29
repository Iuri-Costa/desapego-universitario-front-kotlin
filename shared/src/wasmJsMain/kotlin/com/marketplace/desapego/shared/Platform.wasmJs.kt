package com.marketplace.desapego.shared

import kotlinx.browser.document
import kotlinx.browser.window
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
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
    entrada.onchange = () => {
        const arquivo = entrada.files && entrada.files[0] || null;
        if (arquivo && (!arquivo.type.startsWith('image/') || arquivo.size > 5 * 1024 * 1024)) {
            window.alert('Escolha uma imagem de até 5 MB.');
            callback(null);
            return;
        }
        callback(arquivo);
    };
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
        leitor.result || ''
    );
    leitor.readAsDataURL(arquivo);
}
""",
)

@OptIn(ExperimentalWasmJsInterop::class, ExperimentalEncodingApi::class)
actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) {
    abrirSeletor { arquivo ->
        if (arquivo == null) {
            aoSelecionar(null)
        } else {
            lerArquivo(arquivo) { nome, tipo, dados ->
                val base64 = dados.substringAfter(',', "")
                val conteudo = if (base64.isBlank()) ByteArray(0) else Base64.decode(base64)
                aoSelecionar(ArquivoFoto(nome, conteudo, tipo))
            }
        }
    }
}
