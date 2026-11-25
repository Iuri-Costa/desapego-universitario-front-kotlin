# Desapego Universitário — front Kotlin Multiplatform

Um único código Kotlin/Compose para três alvos:

- **Android** (`androidApp`)
- **Desktop** Windows/Linux/macOS via JVM (`desktopApp`)
- **Web** via Kotlin/Wasm (`webApp`)

O código compartilhado fica em `shared/`: UI (`App.kt`), cliente HTTP (`Api.kt`) e DTOs.

## O que o app já faz

- Checa `GET /healthz` e mostra o status da API no topo.
- Lista `GET /api/v1/anuncios` sem login.
- Login em `POST /api/v1/auth/login`, guardando access/refresh token em memória.
- Lista `GET /api/v1/usuarios/me/anuncios` com Bearer token.
- Envia um PNG 1x1 de teste para `POST /api/v1/anuncios/{id}/imagens` e mostra a URL pública retornada pelo R2.

Não há seletor de arquivos ainda (não existe API comum entre Android/Desktop/Web). O upload de teste serve para validar o caminho completo até a URL pública.

## Versões

- Kotlin 2.4.21
- Compose Multiplatform 1.12.2
- Ktor 3.6.1
- kotlinx.serialization 1.13.0
- Gradle 8.14.4 (wrapper)
- Android Gradle Plugin 8.13.0

## Pré-requisitos

- JDK 17 ou 21
- Android SDK apenas se quiser rodar/buildar o Android
- Navegador com Wasm GC para o web (Chrome/Edge 119+, Firefox 120+, Safari 18.2+)

## URL do backend

O padrão é `https://desapego-universitario-be.onrender.com` (definido em `ApiConfig.DEFAULT_BASE_URL`, no `BuildConfig` Android e na meta tag do Web). Cada plataforma ainda pode sobrescrever sem mudar código Kotlin — útil para testar contra um backend local.

### Desktop

Variável de ambiente ou propriedade de sistema na hora de rodar:

```bash
DESAPEGO_API_URL=http://10.0.2.2:8080 ./gradlew :desktopApp:run

# ou
./gradlew :desktopApp:run -Ddesapego.api.url=http://localhost:8080
```

Sem nada definido, usa o Render.

### Android

O valor é embutido no `BuildConfig.API_BASE_URL` na hora do build. Por padrão já é o Render; para apontar para o emulador:

```bash
./gradlew :androidApp:assembleDebug -Pdesapego.api.url=http://10.0.2.2:8080

# ou
DESAPEGO_API_URL=http://10.0.2.2:8080 ./gradlew :androidApp:assembleDebug
```

Em aparelho físico, use o IP da máquina na rede.

### Web

A meta tag em `webApp/src/wasmJsMain/resources/index.html` já vem com o Render:

```html
<meta name="desapego-api-url" content="https://desapego-universitario-be.onrender.com">
```

Também dá para sobrescrever por querystring, útil para testar sem rebuild:

```text
http://localhost:3000/?api=http%3A%2F%2Flocalhost%3A8080
```

Se o front web for hospedado em outro domínio, adicione essa origem em `CORS_ALLOWED_ORIGINS` no backend. O dev server usa `http://localhost:3000`, já liberado.

## Comandos

Na raiz deste projeto:

```bash
./gradlew :desktopApp:run
./gradlew :webApp:wasmJsBrowserDevelopmentRun
./gradlew :androidApp:assembleDebug
```

Build de produção/distribuição:

```bash
./gradlew :webApp:wasmJsBrowserDistribution
./gradlew :desktopApp:packageUberJarForCurrentOS
```

O jar desktop sai em `desktopApp/build/compose/jars/`; a distribuição web sai em `webApp/build/dist/wasmJs/developmentExecutable/` (ou `productionExecutable` para o task de produção).

Validações já executadas neste projeto:

```bash
./gradlew :desktopApp:classes
./gradlew :webApp:compileKotlinWasmJs
./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
./gradlew :desktopApp:packageUberJarForCurrentOS
```

## Observações

- O suporte web do Compose Multiplatform é Beta. Pode haver mudanças de API entre versões.
- Tokens ficam só em memória: ao fechar o app, é preciso entrar de novo.
- A URL devolvida pelo upload já deve ser `https://pub-811c59a71c7c4c43a016aef067c2cc56.r2.dev/anuncios/...`, configurada no backend via `S3_PUBLIC_BASE_URL`.
- O build Android não foi validado nesta máquina porque não há Android SDK instalado; a configuração Gradle está pronta para quando houver.
