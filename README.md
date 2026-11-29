# Desapego Universitário — front Kotlin Multiplatform

Cliente Kotlin/Compose único para **Android**, **Desktop (JVM)** e **Web (Kotlin/Wasm)**, cobrindo
**todos os endpoints da API v1** do backend `../desapego-universitario-be`.

## O que o app faz

- **Infra:** `/healthz`, `/actuator/health`, `/actuator/info`, `/actuator/metrics`, contrato OpenAPI.
- **Autenticação:** login (senha ou Google), refresh, logout, cadastro, verificação/reenvio de e-mail, recuperação e redefinição de senha.
- **Perfil:** consulta e atualização, anúncios do usuário.
- **Anúncios:** criação, busca com filtros/ordenação, detalhe, categoria, PUT/PATCH/DELETE, imagens (upload, listagem, capa, remoção).
- **Favoritos:** favoritar, desfavoritar, listar favoritos.
- **Mensagens:** envio, histórico da conversa, conversas, marcar como lida.
- **Negociações:** reserva, consulta/histórico/cancelamento, conclusão, avaliações.
- **Denúncias:** registrar, acompanhar, detalhar; moderação administrativa.
- **Notificações:** listagem, contador de não lidas, marcar como lida, registrar/remover dispositivo FCM.
- **Administração:** moderar/remover anúncio, listar/resolver denúncias.

A UI apresenta landing, vitrine de anúncios, detalhe do item, ingresso, cadastro, verificação de e-mail,
recuperação de senha, publicação e edição de anúncios, perfil, favoritos, mensagens, reservas,
notificações, avaliações, denúncias, administração, estado da API, estados visuais e um console com
todas as operações do cliente. O estilo usa caderno rulado, tipografia direta e ações em papel.
Tokens são persistidos por plataforma (Web: `localStorage`; Android: `SharedPreferences`; Desktop: `Preferences`)
e o refresh é rotacionado com uso único.

## Versões

| Item | Versão |
| --- | --- |
| Cliente (semver) | `1.1.4` — único lugar: `gradle.properties` (`appVersion` / `appVersionCode`) |
| API consumida | `v1` (prefixo `/api/v1`) |
| Kotlin | 2.4.21 |
| Compose Multiplatform | 1.12.2 |
| Ktor | 3.6.1 |
| kotlinx.serialization | 1.13.0 |
| Gradle | 9.4.1 (wrapper) |
| Android Gradle Plugin | 9.2.0 (exige `compileSdk = 37`) |
| Android (minSdk / targetSdk) | 23 / 36 |

### Versionamento da API

- O cliente usa **somente** `/api/v1` (`ApiConfig.API_PREFIX`). Não há chamadas sem prefixo nem rotas deprecated
  (`POST /api/v1/usuarios/login` não é usada; o cliente usa `POST /api/v1/auth/login`).
- DTOs usam `String` para enums: valores desconhecidos recebidos do servidor não quebram a desserialização.
- `Json.ignoreUnknownKeys = true`: campos novos adicionados em `v1` são ignorados com segurança.
- Paginação segue o contrato `content/page/size/totalElements/totalPages/first/last`.
- Erros são convertidos em `ApiException`, com `codigo`, `status`, `mensagem` e `correlationId` do `ErroResponse`.
- A versão do app vem de `appVersion`: `BuildConfig.APP_VERSION` no Android,
  `-Ddesapego.app.version` no desktop e meta tag `desapego-app-version` na web.

### Versionamento do repositório

`appVersion`/`appVersionCode` em `gradle.properties` são a fonte única de versão do cliente.
Ao publicar uma mudança compatível, incrementar patch; novas funcionalidades compatíveis, minor;
mudanças incompatíveis na UI/contrato consumido, major — e criar a tag `vX.Y.Z` correspondente.

## URL do backend

O padrão é `https://desapego-universitario-be.onrender.com` (`ApiConfig.DEFAULT_BASE_URL`).
Cada plataforma pode sobrescrever sem mudar código Kotlin.

### Desktop

```bash
DESAPEGO_API_URL=http://10.0.2.2:8080 ./gradlew :desktopApp:run
# ou
./gradlew :desktopApp:run -Ddesapego.api.url=http://localhost:8080
```

### Android

```bash
./gradlew :androidApp:assembleDebug -Pdesapego.api.url=http://10.0.2.2:8080
# ou
DESAPEGO_API_URL=http://10.0.2.2:8080 ./gradlew :androidApp:assembleDebug
```

### Web

A meta tag em `webApp/src/wasmJsMain/resources/index.html` define o padrão: `/proxy`, uma Pages Function
que encaminha as chamadas ao backend sem enviar `Origin`, evitando bloqueio CORS no navegador.
Sobrescreva por querystring:

```text
http://localhost:3000/?api=http%3A%2F%2Flocalhost%3A8080
```

Chamadas diretas ao backend continuam exigindo a origem em `CORS_ALLOWED_ORIGINS`; o proxy não.
Consultas `GET` públicas ficam em cache no edge por 30 segundos; as demais requisições são encaminhadas
sem cache. O bundle omite mapas de código e usa `Cache-Control` imutável para os binários `.wasm`.

## Login com Google

O botão **Entrar com Google** aparece somente quando há Client ID configurado. O fluxo termina no
backend (`POST /api/v1/auth/google`), que valida o ID token e emite os tokens do app; contas novas
são criadas apenas para e-mails institucionais aceitos pelo backend.

- **Backend:** defina `GOOGLE_CLIENT_IDS` (ou `GOOGLE_CLIENT_ID`) com os Client IDs Web e/ou Android
  aceitos. Sem isso, o endpoint responde `401`.
- **Web (Wasm):** adicione a meta tag em `webApp/src/wasmJsMain/resources/index.html`:

  ```html
  <meta name="google-client-id" content="SEU_CLIENT_ID_WEB.apps.googleusercontent.com">
  ```

  Também é possível passar `?google=SEU_CLIENT_ID_WEB...` na URL. Cadastre no Console do Google a URI
  de redirecionamento `https://<seu-dominio>/google-callback.html` (no dev:
  `http://localhost:3000/google-callback.html`). A página `google-callback.html` devolve o ID token
  à janela principal por `postMessage`, validando `state` e `nonce`.
- **Android:** informe o Client ID Android (tipo *Android*) na compilação:

  ```bash
  ./gradlew :androidApp:assembleDebug -Pdesapego.google.client.id=SEU_CLIENT_ID_ANDROID
  # ou
  GOOGLE_CLIENT_ID=SEU_CLIENT_ID_ANDROID ./gradlew :androidApp:assembleDebug
  ```

  Registre a fingerprint SHA-1 do app no mesmo cliente OAuth do Console do Google.
- **Desktop:** sem fluxo OAuth nativo; o login continua disponível por senha.

## Publicação na Cloudflare Pages

O workflow `.github/workflows/deploy-pages.yml` compila o Kotlin/Wasm e publica
`webApp/build/dist/wasmJs/productionExecutable` a cada push em `main`. O projeto chama-se
`desapego-universitario-front` e a URL padrão é `https://desapego-universitario-front.pages.dev`.

Antes do primeiro deploy, cadastre dois secrets no repositório (`Settings → Secrets and variables → Actions`):

| Secret | Obtenção |
| --- | --- |
| `CLOUDFLARE_ACCOUNT_ID` | Dashboard da Cloudflare → visão geral da conta |
| `CLOUDFLARE_API_TOKEN` | `My Profile → API Tokens`, com permissão `Account:Cloudflare Pages:Edit` |

O token precisa de acesso à conta que hospeda o projeto. O workflow cria o projeto caso ele não exista
e usa `--branch=main` como deployment de produção.

Deploy manual, com as mesmas credenciais no ambiente:

```bash
./gradlew :webApp:wasmJsBrowserDistribution
CLOUDFLARE_API_TOKEN=... CLOUDFLARE_ACCOUNT_ID=... \
  npx --yes wrangler@4.168.0 pages deploy webApp/build/dist/wasmJs/productionExecutable \
  --project-name=desapego-universitario-front --branch=main
```

O diretório `functions/proxy` na raiz é publicado junto com o bundle e precisa estar presente no
comando de deploy. O arquivo `_headers` incluído no bundle garante o MIME `application/wasm` para
os binários. Se alguma tela usar URL direta ao backend, adicione
`https://desapego-universitario-front.pages.dev` em `CORS_ALLOWED_ORIGINS` no backend.

## Comandos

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

Validações:

```bash
./gradlew build
./gradlew :androidApp:compileDebugKotlin
./gradlew :desktopApp:compileKotlin
./gradlew :webApp:compileKotlinWasmJs
./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

## Observações

- Suporte web do Compose Multiplatform é Beta; pode haver mudanças de API entre versões.
- Tokens são restaurados do armazenamento local; ao fechar o app, a sessão é mantida até expirar ou ser encerrada.
- Enums são enviados em maiúsculas e recebidos como `String`, seguindo a política de compatibilidade do backend.
- "Selecionar foto do computador" abre o seletor nativo no navegador e no Android; são aceitos JPEG, PNG e WebP
  de até 2 MB, lidos em base64 e enviados ao endpoint de imagens do anúncio.
- Build Android validado com Android SDK (API 37 + Build-Tools 37). Defina `ANDROID_HOME` ou `sdk.dir` em
  `local.properties` (arquivo ignorado pelo git).
- AGP 9.2 exige `android.builtInKotlin=false` e `android.newDsl=false` enquanto o módulo `shared` combina
  `com.android.library` com `org.jetbrains.kotlin.multiplatform`. A migração para
  `com.android.kotlin.multiplatform.library` remove essas opções e é necessária antes de atualizar para AGP 10.
- `org.gradle.jvmargs` fixa `-XX:+UseParallelGC` para evitar um `SIGSEGV` do coletor G1 em JDK 21.0.13.
