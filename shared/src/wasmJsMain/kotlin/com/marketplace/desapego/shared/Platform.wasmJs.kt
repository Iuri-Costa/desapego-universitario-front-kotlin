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

actual fun googleClientId(): String {
    val daMeta = document.querySelector("meta[name='google-client-id']")
        ?.getAttribute("content")
        ?.takeIf { it.isNotBlank() }

    val daQuery = window.location.search
        .trimStart('?')
        .split('&')
        .firstNotNullOfOrNull { parametro ->
            val partes = parametro.split('=', limit = 2)
            if (partes.size == 2 && partes[0] == "google") partes[1].takeIf { it.isNotBlank() } else null
        }

    return daMeta ?: daQuery ?: ""
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun abrirGoogle(clientId: String, redirectUri: String, callback: (String?) -> Unit): Unit = js(
    """
{
    var nonce = '';
    var caracteres = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    var aleatorios = new Uint32Array(16);
    if (window.crypto && window.crypto.getRandomValues) window.crypto.getRandomValues(aleatorios);
    for (var i = 0; i < aleatorios.length; i++) nonce += caracteres[aleatorios[i] % caracteres.length];

    function decodificar(token) {
        try {
            var parte = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
            var texto = decodeURIComponent(Array.prototype.map.call(atob(parte), function (caractere) {
                return '%' + ('00' + caractere.charCodeAt(0).toString(16)).slice(-2);
            }).join(''));
            return JSON.parse(texto);
        } catch (erro) {
            return null;
        }
    }

    var url = 'https://accounts.google.com/o/oauth2/v2/auth?client_id=' + encodeURIComponent(clientId)
        + '&redirect_uri=' + encodeURIComponent(redirectUri)
        + '&response_type=id_token'
        + '&scope=' + encodeURIComponent('openid email profile')
        + '&nonce=' + encodeURIComponent(nonce)
        + '&state=' + encodeURIComponent(nonce)
        + '&prompt=select_account';
    var janela = window.open(url, 'desapego-google-login', 'width=520,height=640');
    if (!janela) { callback(null); return; }

    var temporizador = null;
    function limpar() {
        if (temporizador !== null) window.clearInterval(temporizador);
        window.removeEventListener('message', ouvir);
        try { janela.close(); } catch (erro) {}
    }
    function ouvir(evento) {
        if (evento.origin !== window.location.origin) return;
        var dados = evento.data || {};
        if (dados.tipo !== 'desapego-google') return;
        limpar();
        if (dados.state !== nonce || !dados.idToken) { callback(null); return; }
        var claims = decodificar(dados.idToken);
        callback(claims && claims.nonce === nonce ? dados.idToken : null);
    }
    window.addEventListener('message', ouvir);
    temporizador = window.setInterval(function () {
        if (janela.closed) { limpar(); callback(null); }
    }, 500);
}
""",
)

actual fun solicitarIdTokenGoogle(aoReceber: (String?) -> Unit) {
    val clientId = googleClientId()
    if (clientId.isBlank()) {
        aoReceber(null)
        return
    }
    abrirGoogle(clientId, "${window.location.origin}/google-callback.html", aoReceber)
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
