# Desapego Universitário — front Kotlin Multiplatform

Cliente Kotlin/Compose único para **Android**, **Desktop (JVM)** e **Web (Kotlin/Wasm)**, cobrindo
**todos os endpoints da API v1** do backend `../desapego-universitario-be`.

## O que o app faz

- **Infra:** `/healthz`, `/actuator/health`, `/actuator/info`, `/actuator/metrics`, contrato OpenAPI.
- **Autenticação:** login, refresh, logout, cadastro, verificação/reenvio de e-mail, recuperação e redefinição de senha.
- **Perfil:** consulta e atualização, anúncios do usuário.
- **Anúncios:** criação, busca com filtros/ordenação, detalhe, categoria, PUT/PATCH/DELETE, imagens (upload, listagem, capa, remoção).
- **Favoritos:** favoritar, desfavoritar, listar favoritos.
- **Mensagens:** envio, histórico da conversa, conversas, marcar como lida.
- **Negociações:** reserva, consulta/histórico/cancelamento, conclusão, avaliações.
- **Denúncias:** registrar, acompanhar, detalhar; moderação administrativa.
- **Notificações:** listagem, contador de não lidas, marcar como lida, registrar/remover dispositivo FCM.
- **Administração:** moderar/remover anúncio, listar/resolver denúncias.

A UI é um console simples: escolha uma seção, preencha os parâmetros e veja a resposta bruta.
A vitrine inicial mostra os anúncios públicos. Tokens ficam apenas em memória.

## Versões

| Item | Versão |
| --- | --- |
| Cliente (semver) | `1.0.0` — único lugar: `gradle.properties` (`appVersion` / `appVersionCode`) |
| API consumida | `v1` (prefixo `/api/v1`) |
| Kotlin | 2.4.21 |
| Compose Multiplatform | 1.12.2 |
| Ktor | 3.6.1 |
| kotlinx.serialization | 1.13.0 |
| Gradle | 8.14.4 (wrapper) |
| Android Gradle Plugin | 8.13.0 |

### Versionamento da API

- O cliente usa **somente** `/api/v1` (`ApiConfig.API_PREFIX`). Não há chamadas sem prefixo nem rotas deprecated
  (`POST /api/v1/usuarios/login` não é usada; o cliente usa `POST /api/v1/auth/login`).
- DTOs usam `String` para enums: valores desconhecidos recebidos do servidor não quebram a desserialização.
- `Json.ignoreUnknownKeys = true`: campos novos adicionados em `v1` são ignorados com segurança.
- Paginação segue o contrato `content/page/size/totalElements/totalPages/first/last`.
- Erros são convertidos em `ApiException`, com `codigo`, `status`, `mensagem` e `correlationId` do `ErroResponse`.
- A versão do app é exibida no topo da UI e vem de `appVersion`: `BuildConfig.APP_VERSION` no Android,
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

A meta tag em `webApp/src/wasmJsMain/resources/index.html` define o padrão. Sobrescreva por querystring:

```text
http://localhost:3000/?api=http%3A%2F%2Flocalhost%3A8080
```

Se o front web for hospedado em outro domínio, adicione essa origem em `CORS_ALLOWED_ORIGINS` no backend.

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
./gradlew :desktopApp:classes
./gradlew :webApp:compileKotlinWasmJs
./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
./gradlew :desktopApp:packageUberJarForCurrentOS
```

## Observações

- Suporte web do Compose Multiplatform é Beta; pode haver mudanças de API entre versões.
- Tokens em memória: ao fechar o app, é preciso entrar de novo.
- Enums são enviados em maiúsculas e recebidos como `String`, seguindo a política de compatibilidade do backend.
- Upload de imagem no console usa um PNG 1x1 de teste (não há seletor de arquivos comum entre as plataformas).
- Build Android não validado nesta máquina se não houver Android SDK instalado.
