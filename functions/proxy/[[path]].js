const BACKEND = "https://desapego-universitario-be.onrender.com";
const CABECALHOS_IGNORADOS = new Set([
  "host",
  "origin",
  "referer",
  "cf-connecting-ip",
  "cf-ray",
  "content-length",
  "content-encoding",
]);

export async function onRequest({ request, params }) {
  const caminho = Array.isArray(params.path) ? params.path.join("/") : params.path || "";
  if (caminho === "imagem") return proxyImagem(request);
  const destino = new URL(`/${caminho}`, BACKEND);
  destino.search = new URL(request.url).search;

  const cabecalhos = new Headers();
  for (const [chave, valor] of request.headers) {
    if (!CABECALHOS_IGNORADOS.has(chave.toLowerCase())) {
      cabecalhos.set(chave, valor);
    }
  }

  const metodo = request.method.toUpperCase();
  const cacheavel = metodo === "GET" && !cabecalhos.has("Authorization");
  const chaveCache = new Request(destino.toString(), { method: "GET" });
  if (cacheavel) {
    const emCache = await caches.default.match(chaveCache);
    if (emCache) {
      return new Response(emCache.body, {
        status: emCache.status,
        headers: {
          "Content-Type": emCache.headers.get("content-type") || "application/json",
          "Cache-Control": "public, max-age=30",
        },
      });
    }
  }

  const corpo = metodo === "GET" || metodo === "HEAD" ? undefined : await request.arrayBuffer();
  const resposta = await fetch(destino, {
    method: metodo,
    headers: cabecalhos,
    body: corpo,
    redirect: "manual",
  });

  if (cacheavel && resposta.ok) {
    const corpoTexto = await resposta.clone().text();
    await caches.default.put(
      chaveCache,
      new Response(corpoTexto, {
        status: resposta.status,
        headers: {
          "Content-Type": resposta.headers.get("content-type") || "application/json",
          "Cache-Control": "public, max-age=30",
        },
      }),
    );
  }

  const cabecalhosResposta = new Headers();
  for (const [chave, valor] of resposta.headers) {
    const normalizada = chave.toLowerCase();
    if (
      normalizada.startsWith("access-control-") ||
      normalizada === "content-encoding" ||
      normalizada === "content-length" ||
      normalizada === "transfer-encoding"
    ) {
      continue;
    }
    cabecalhosResposta.set(chave, valor);
  }

  return new Response(resposta.body, {
    status: resposta.status,
    statusText: resposta.statusText,
    headers: cabecalhosResposta,
  });
}

async function proxyImagem(request) {
  const origem = new URL(request.url);
  const valor = origem.searchParams.get("url");
  if (!valor) return new Response("Parâmetro url ausente", { status: 400 });

  let alvo;
  try {
    alvo = new URL(valor);
  } catch {
    return new Response("URL inválida", { status: 400 });
  }

  const permitido = alvo.protocol === "https:" &&
    (alvo.hostname === new URL(BACKEND).hostname || alvo.hostname.endsWith(".r2.dev"));
  if (!permitido) return new Response("Origem de imagem não permitida", { status: 403 });

  const chaveCache = new Request(alvo.toString(), { method: "GET" });
  const emCache = await caches.default.match(chaveCache);
  if (emCache) {
    return new Response(emCache.body, {
      status: emCache.status,
      headers: {
        "Content-Type": emCache.headers.get("content-type") || "application/octet-stream",
        "Cache-Control": "public, max-age=3600",
      },
    });
  }

  const resposta = await fetch(alvo, { redirect: "manual" });
  if (resposta.ok) {
    await caches.default.put(
      chaveCache,
      new Response(await resposta.clone().arrayBuffer(), {
        status: resposta.status,
        headers: {
          "Content-Type": resposta.headers.get("content-type") || "application/octet-stream",
          "Cache-Control": "public, max-age=3600",
        },
      }),
    );
  }

  const cabecalhos = new Headers();
  const tipo = resposta.headers.get("content-type");
  if (tipo) cabecalhos.set("Content-Type", tipo);
  cabecalhos.set("Cache-Control", "public, max-age=3600");
  return new Response(resposta.body, {
    status: resposta.status,
    statusText: resposta.statusText,
    headers: cabecalhos,
  });
}
