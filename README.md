# 360Sensor

App Android nativo (Kotlin + Jetpack Compose) que **agrega todas as entradas do
aparelho** numa única tela ao vivo. Nenhum celular expõe "todos os sensores" por
uma única API — o app junta várias fontes e normaliza cada leitura num formato
exibível.

## O que ele lê

| Fonte | API Android | Entradas |
|---|---|---|
| Sensores físicos | `SensorManager` (`TYPE_ALL`) | acelerômetro, giroscópio, magnetômetro, **luz** (lux), proximidade, **barômetro** (pressão), temperatura, umidade, contador de passos, vetor de rotação, gravidade… |
| Ruído | `AudioRecord` | amplitude do microfone convertida em **dB** (RMS → dBFS) |
| Localização | `FusedLocationProvider` | latitude, longitude, altitude, velocidade, precisão |
| Sistema | `BatteryManager`, `ConnectivityManager` | nível/estado da bateria, tipo de rede |

A enumeração é automática: `getSensorList(Sensor.TYPE_ALL)` descobre o que o
hardware tiver, então o app se adapta a cada aparelho.

## Arquitetura

```
MainActivity            → pede permissões em runtime (mic, GPS) e monta a UI Compose
 └─ SensorViewModel      → agrega TODAS as fontes num único StateFlow
     ├─ SensorRepository → SensorManager: enumera + ouve todos os sensores (Flow)
     ├─ AudioNoiseMeter  → AudioRecord: RMS do PCM → dBFS
     ├─ LocationSource   → FusedLocationProvider: GPS
     └─ SystemInfoSource → BatteryManager + ConnectivityManager (polling)
 └─ SensorScreen         → lista agrupada por categoria, valores ao vivo
```

Cada fonte vira uma lista de `SensorReading` (modelo único), agrupada por
`SensorCategory` na tela.

## Requisitos

- Android Studio (Ladybug ou mais novo)
- JDK 17
- Android SDK Platform 35, Build-Tools 35
- `minSdk 26` (Android 8.0) · `targetSdk 35`

## Rodar em desenvolvimento

1. Abra a pasta no Android Studio (ele baixa o SDK/AGP na primeira sincronização).
2. Conecte um aparelho físico (o emulador não tem sensores reais de luz, barômetro etc.).
3. Run ▶. O app pede permissão de microfone e localização ao abrir.

Ou pela linha de comando:

```bash
./gradlew assembleDebug          # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # instala no aparelho conectado
```

> Crie um `local.properties` com `sdk.dir=/caminho/para/Android/sdk` (o Android
> Studio faz isso automaticamente).

## Build de release

O `app/build.gradle.kts` já está configurado com minificação, shrink de recursos
e assinatura automática **se** existir um `keystore.properties`. Veja o passo a
passo completo em **[docs/PUBLICACAO.md](docs/PUBLICACAO.md)**.

```bash
./gradlew bundleRelease          # gera o .aab assinado para a Play Store
./gradlew assembleRelease        # gera o .apk assinado (distribuição direta)
```

## Publicação

Guia completo (criar keystore, gerar o `.aab`, subir no Play Console, ficha da
loja, política de privacidade): **[docs/PUBLICACAO.md](docs/PUBLICACAO.md)**.

Materiais prontos para copiar/colar na loja:
- **[docs/FICHA-LOJA.md](docs/FICHA-LOJA.md)** — título, descrições, justificativa de permissões
- **[docs/PRIVACIDADE.md](docs/PRIVACIDADE.md)** — política de privacidade

## Licença

Defina a licença do projeto conforme sua necessidade (ex.: MIT).
