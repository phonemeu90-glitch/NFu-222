# NFU Relay - NFC Payment Relay Application

Um aplicativo Android robusto e moderno para relay de comunicação NFC via WebSocket, permitindo que dois dispositivos Android troquem mensagens APDU em tempo real através de um servidor online.

## 🎯 Funcionalidades

- **HCE (Host-based Card Emulation)**: Emula um cartão NFC para comunicação com leitores
- **WebSocket em Tempo Real**: Comunicação bidirecional com o servidor
- **Processamento de APDU**: Suporte completo a comandos ISO/IEC 7816-4
- **Material Design 3**: Interface moderna e responsiva
- **Gerenciamento de Salas**: Pareamento automático de dispositivos
- **Logs Detalhados**: Histórico completo de transações APDU
- **Arquitetura MVVM**: Código limpo e testável

## 📋 Requisitos

- Android SDK 34+
- Kotlin 1.9.10+
- Gradle 8.1.0+
- Mínimo Android 5.0 (API 21) para HCE
- Dispositivo com suporte a NFC

## 🚀 Como Compilar

### 1. Preparar o Ambiente

```bash
# Clonar ou extrair o projeto
cd NFURelayApp

# Sincronizar dependências (via Android Studio ou CLI)
./gradlew clean build
```

### 2. Compilar o APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requer keystore)
./gradlew assembleRelease \
  -Pandroid.injected.signing.store.file=/path/to/keystore.jks \
  -Pandroid.injected.signing.store.password=password \
  -Pandroid.injected.signing.key.alias=key_alias \
  -Pandroid.injected.signing.key.password=key_password
```

### 3. Instalar no Dispositivo

```bash
# Debug
./gradlew installDebug

# Ou manualmente
adb install build/outputs/apk/debug/app-debug.apk
```

## 📱 Como Usar

### Tela de Login
1. Insira um UUID único para o dispositivo
2. Configure o URL do servidor (padrão: `https://nfupayrelay-fbxdzavo.manus.space`)
3. Clique em "Login"

### Dashboard
1. Visualize salas disponíveis
2. Crie uma nova sala ou entre em uma existente
3. Monitore o status da conexão WebSocket

### Tela de Relay
1. Ative o HCE (Host Card Emulation)
2. Aproxime outro dispositivo NFC
3. Observe os APDUs sendo trocados em tempo real
4. Visualize logs detalhados de cada transação

## 🏗️ Arquitetura

```
NFURelayApp/
├── src/main/
│   ├── kotlin/com/nfu/relay/
│   │   ├── MainActivity.kt                 # Entrada principal
│   │   ├── nfc/
│   │   │   ├── NFUHostApduService.kt      # Serviço HCE
│   │   │   └── APDUProcessor.kt           # Processamento de APDU
│   │   ├── network/
│   │   │   ├── WebSocketManager.kt        # Gerenciador WebSocket
│   │   │   ├── ApiService.kt              # Cliente REST
│   │   │   └── ConnectionState.kt         # Estados de conexão
│   │   ├── data/
│   │   │   └── repository/
│   │   │       ├── AuthRepository.kt      # Autenticação
│   │   │       └── RelayRepository.kt     # Lógica de relay
│   │   ├── ui/
│   │   │   ├── screens/
│   │   │   │   ├── LoginScreen.kt
│   │   │   │   ├── DashboardScreen.kt
│   │   │   │   ├── RelayScreen.kt
│   │   │   │   └── SettingsScreen.kt
│   │   │   ├── viewmodel/
│   │   │   │   ├── LoginViewModel.kt
│   │   │   │   ├── DashboardViewModel.kt
│   │   │   │   └── RelayViewModel.kt
│   │   │   └── theme/
│   │   │       ├── Theme.kt
│   │   │       └── Typography.kt
│   │   └── di/
│   │       └── AppModule.kt               # Injeção de dependências
│   ├── AndroidManifest.xml
│   └── res/
│       ├── xml/apduservice.xml
│       └── values/strings.xml
├── build.gradle.kts
└── README.md
```

## 🔧 Configuração

### Servidor WebSocket

Altere a URL do servidor em `AppModule.kt`:

```kotlin
.baseUrl("https://seu-servidor.com/")
```

### AIDs (Application IDs)

Modifique os AIDs em `apduservice.xml`:

```xml
<aid-filter android:name="F0010203040506" />
```

### Timeouts

Configure timeouts em `WebSocketManager.kt`:

```kotlin
.connectTimeout(30, TimeUnit.SECONDS)
.readTimeout(30, TimeUnit.SECONDS)
```

## 📊 Fluxo de Dados

```
Dispositivo A (HCE Emulator)
    ↓
Leitor NFC
    ↓
Dispositivo B (Reader)
    ↓
WebSocket Server
    ↓
Dispositivo A (via WebSocket)
    ↓
HCE Service
    ↓
Response APDU
```

## 🔐 Segurança

- ✅ SSL/TLS para WebSocket (wss://)
- ✅ Validação de AIDs
- ✅ Autenticação via token
- ✅ Timeout de 300ms para APDU
- ✅ Limite de tamanho de APDU (~1KB)

## 🧪 Testes

```bash
# Executar testes unitários
./gradlew test

# Executar testes de instrumentação
./gradlew connectedAndroidTest

# Com cobertura
./gradlew testDebugUnitTestCoverage
```

## 📦 Dependências Principais

- **Jetpack Compose**: UI moderna
- **Coroutines**: Programação assíncrona
- **OkHttp**: Cliente HTTP com WebSocket
- **Retrofit**: Cliente REST
- **Room**: Banco de dados local
- **Hilt**: Injeção de dependências
- **Timber**: Logging

## 🐛 Troubleshooting

### HCE não funciona
- Verifique se o dispositivo suporta HCE
- Confirme que o AID está registrado corretamente
- Reinicie o NFC do dispositivo

### WebSocket não conecta
- Verifique a URL do servidor
- Confirme que o certificado SSL é válido
- Verifique firewall e permissões de rede

### APDUs não são processados
- Verifique os logs em Logcat
- Confirme que o outro dispositivo está com NFC ativo
- Teste com um leitor NFC físico

## 📄 Licença

MIT License

## 👨‍💻 Autor

Desenvolvido por Manus AI

## 📞 Suporte

Para suporte, abra uma issue ou entre em contato com o servidor em `https://nfupayrelay-fbxdzavo.manus.space`
