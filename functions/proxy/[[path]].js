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
