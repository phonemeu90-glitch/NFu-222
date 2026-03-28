# NFU Relay Android App - Guia de Compilação

## Visão Geral

Este é um aplicativo Android completo e robusto para relay NFC que se conecta ao servidor online em `https://nfupayrelay-fbxdzavo.manus.space/`.

## Requisitos

- **Android SDK**: API 21+ (Android 5.0)
- **Target SDK**: API 34 (Android 14)
- **Kotlin**: 1.9.21
- **Gradle**: 8.2
- **Java**: JDK 17+

## Estrutura do Projeto

```
NFURelayApp/
├── app/
│   ├── build.gradle.kts          # Dependências do app
│   └── src/
│       └── main/
│           ├── kotlin/
│           │   └── com/nfu/relay/
│           │       ├── MainActivity.kt
│           │       ├── App.kt
│           │       ├── network/         # API e WebSocket
│           │       ├── nfc/             # Serviço HCE
│           │       ├── data/            # Repositórios
│           │       ├── di/              # Injeção de dependências
│           │       └── ui/              # Telas Compose
│           ├── res/
│           │   ├── values/
│           │   │   ├── strings.xml
│           │   │   ├── colors.xml
│           │   │   └── themes.xml
│           │   └── xml/
│           │       ├── apduservice.xml
│           │       ├── data_extraction_rules.xml
│           │       └── backup_rules.xml
│           └── AndroidManifest.xml
├── build.gradle.kts              # Configuração do projeto
├── settings.gradle.kts           # Configuração de módulos
├── gradle.properties             # Propriedades do Gradle
├── gradlew                       # Gradle Wrapper (Unix)
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
└── proguard-rules.pro            # Regras de otimização
```

## Compilação

### Opção 1: Usando Gradle Wrapper (Recomendado)

```bash
# Compilar APK de debug
./gradlew assembleDebug

# Compilar APK de release
./gradlew assembleRelease

# Compilar e instalar em dispositivo conectado
./gradlew installDebug

# Executar testes
./gradlew test
```

### Opção 2: Usando Android Studio

1. Abra Android Studio
2. Selecione "Open an existing Android Studio project"
3. Navegue até a pasta `NFURelayApp`
4. Aguarde o Gradle sincronizar
5. Clique em "Build" → "Build Bundle(s) / APK(s)" → "Build APK(s)"

### Opção 3: Usando APK Studio

1. Abra APK Studio
2. Selecione "Import Project"
3. Navegue até `NFURelayApp`
4. Clique em "Build"

## Dependências Principais

- **Jetpack Compose**: UI moderna e reativa
- **Material Design 3**: Design system
- **Hilt**: Injeção de dependências
- **Retrofit 2**: Cliente HTTP
- **OkHttp 3**: Networking com interceptadores
- **WebSocket**: Comunicação em tempo real
- **Room**: Banco de dados local
- **Coroutines**: Programação assíncrona
- **Timber**: Logging

## Configuração

### Servidor

O aplicativo está configurado para se conectar ao servidor em:
- **Base URL**: `https://nfupayrelay-fbxdzavo.manus.space/`
- **WebSocket**: `wss://nfupayrelay-fbxdzavo.manus.space`

### Permissões

O app requer as seguintes permissões:
- `android.permission.NFC` - Para comunicação NFC
- `android.permission.INTERNET` - Para conexão com servidor
- `android.permission.ACCESS_NETWORK_STATE` - Para verificar estado da rede
- `android.permission.CHANGE_NETWORK_STATE` - Para gerenciar conexões
- `android.permission.WRITE_EXTERNAL_STORAGE` - Para logs
- `android.permission.READ_EXTERNAL_STORAGE` - Para logs

### Features Obrigatórias

- `android.hardware.nfc` - NFC obrigatório
- `android.hardware.nfc.hce` - Host Card Emulation obrigatório

## Recursos Implementados

### Autenticação
- Login com conta e senha
- Geração automática de UUID do dispositivo
- Gerenciamento de token

### NFC
- Host Card Emulation (HCE) para emular cartão de pagamento
- Processamento de comandos APDU
- Suporte a múltiplos AIDs (VISA, Mastercard, AMEX, NFU custom)

### Rede
- API REST para login e configuração
- WebSocket para relay de APDU em tempo real
- Reconexão automática com backoff exponencial
- Suporte a 8 canais lógicos

### UI
- Material Design 3
- Tema claro/escuro automático
- Telas: Login, Dashboard, Relay, Configurações
- Indicadores de status em tempo real

## Compilação para Produção

### Assinatura de APK

1. Gere uma chave de assinatura:
```bash
keytool -genkey -v -keystore release.keystore -keyalg RSA -keysize 2048 -validity 10000 -alias nfu_relay
```

2. Configure em `local.properties`:
```properties
RELEASE_STORE_FILE=../release.keystore
RELEASE_STORE_PASSWORD=sua_senha
RELEASE_KEY_ALIAS=nfu_relay
RELEASE_KEY_PASSWORD=sua_senha
```

3. Compile:
```bash
./gradlew assembleRelease
```

O APK assinado estará em: `app/build/outputs/apk/release/app-release.apk`

## Troubleshooting

### Erro: "SDK not found"
- Instale o Android SDK via Android Studio
- Configure `ANDROID_HOME` em variáveis de ambiente

### Erro: "Gradle sync failed"
- Limpe o cache: `./gradlew clean`
- Resincronize: `./gradlew sync`

### Erro: "NFC permission denied"
- Certifique-se de que o dispositivo tem NFC
- Habilite NFC nas configurações do dispositivo

### Erro: "WebSocket connection failed"
- Verifique a conexão de internet
- Confirme que o servidor está online
- Verifique os logs: `adb logcat | grep NFURelay`

## Testes

```bash
# Executar testes unitários
./gradlew test

# Executar testes instrumentados
./gradlew connectedAndroidTest

# Gerar relatório de cobertura
./gradlew testDebugUnitTestCoverage
```

## Logs

Visualize os logs do app:
```bash
adb logcat | grep NFURelay
```

## Próximos Passos

1. Teste o login com suas credenciais
2. Conecte dois dispositivos Android
3. Um dispositivo atua como emulador HCE
4. Outro dispositivo atua como leitor NFC
5. Teste a transmissão de APDU entre os dispositivos

## Suporte

Para problemas ou dúvidas, verifique:
- Logs do aplicativo
- Documentação do servidor em `https://nfupayrelay-fbxdzavo.manus.space/`
- Código-fonte em `src/main/kotlin/com/nfu/relay/`

---

**Versão**: 1.0.0  
**Data**: 28 de Março de 2026  
**Status**: Pronto para compilação
