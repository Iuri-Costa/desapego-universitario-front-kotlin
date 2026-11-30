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

@OptIn(ExperimentalWasmJsInterop::class)
private fun lerTokensStorage(callback: (String?, String?) -> Unit): Unit = js(
    """
{
    var access = null;
    var refresh = null;
    try {
        access = window.localStorage.getItem('desapego.accessToken');
        refresh = window.localStorage.getItem('desapego.refreshToken');
    } catch (e) {
        access = null;
        refresh = null;
    }
    callback(access, refresh);
}
""",
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun gravarTokensStorage(access: String?, refresh: String?): Unit = js(
    """
{
    try {
        if (access === null) window.localStorage.removeItem('desapego.accessToken');
        else window.localStorage.setItem('desapego.accessToken', access);
        if (refresh === null) window.localStorage.removeItem('desapego.refreshToken');
        else window.localStorage.setItem('desapego.refreshToken', refresh);
    } catch (e) {}
}
""",
)

actual fun carregarTokensSalvos(): TokensSalvos? {
    var encontrados: TokensSalvos? = null
    lerTokensStorage { access, refresh ->
        if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) {
            encontrados = TokensSalvos(access, refresh)
        }
    }
    return encontrados
}

actual fun persistirTokensSalvos(accessToken: String?, refreshToken: String?) {
    gravarTokensStorage(
        accessToken?.takeIf { it.isNotBlank() },
        refreshToken?.takeIf { it.isNotBlank() },
    )
}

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

private fun codificarUrl(url: String): String = buildString {
    for (caractere in url) {
        when (caractere) {
            in 'A'..'Z', in 'a'..'z', in '0'..'9', '-', '_', '.', '~' -> append(caractere)
            else -> for (byte in caractere.toString().encodeToByteArray()) {
                append('%')
                append(byte.toInt().and(0xff).toString(16).uppercase().padStart(2, '0'))
            }
        }
    }
}

actual fun urlImagemProxy(url: String): String {
    if (url.startsWith("data:", true)) return url
    if (url.startsWith("${window.location.origin}/")) return url
    return "${window.location.origin}/proxy/imagem?url=${codificarUrl(url)}"
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun abrirSeletor(callback: (JsAny?) -> Unit): Unit = js(
    """
{
    const entrada = document.createElement('input');
    entrada.type = 'file';
    entrada.accept = 'image/jpeg,image/png,image/webp';
    entrada.onchange = () => {
        const arquivo = entrada.files && entrada.files[0] || null;
        if (!arquivo) {
            callback(null);
            return;
        }
        const tipo = arquivo.type || (/\.jpe?g$/i.test(arquivo.name) ? 'image/jpeg'
            : /\.png$/i.test(arquivo.name) ? 'image/png'
            : /\.webp$/i.test(arquivo.name) ? 'image/webp' : '');
        if (!['image/jpeg', 'image/png', 'image/webp'].includes(tipo) || arquivo.size > 2 * 1024 * 1024) {
            window.alert('Escolha uma imagem JPEG, PNG ou WebP de até 2 MB.');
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
    const tipo = arquivo.type || (/\.jpe?g$/i.test(arquivo.name) ? 'image/jpeg'
        : /\.png$/i.test(arquivo.name) ? 'image/png'
        : /\.webp$/i.test(arquivo.name) ? 'image/webp' : 'image/png');
    leitor.onload = () => callback(
        arquivo.name,
        tipo,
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
