# KMP Starter

[![CI](https://github.com/dvillasxUdg/kmp-starter/actions/workflows/ci.yml/badge.svg)](https://github.com/dvillasxUdg/kmp-starter/actions/workflows/ci.yml)

Plantilla para crear apps de Android e iOS con Kotlin Multiplatform y Compose Multiplatform.

## Requisitos

- JDK 21
- Android Studio con el SDK de Android 37
- Para iOS: una Mac con Xcode 26 o posterior

## Ejecutar

**Android:** abre la carpeta en Android Studio y ejecuta `androidApp`, o instala desde la terminal:

```shell
./gradlew :androidApp:installDebug
```

**iOS:** abre `iosApp/iosApp.xcodeproj` en Xcode, elige un simulador y presiona Run. Para un iPhone físico, crea `iosApp/Configuration/Local.xcconfig` con tu equipo:

```
TEAM_ID=TU_TEAM_ID
```

## Comandos

| Comando | Qué hace |
|---|---|
| `./gradlew ktlintCheck` | Revisa el estilo |
| `./gradlew ktlintFormat` | Corrige el estilo |
| `./gradlew :shared:testAndroidHostTest` | Pruebas compartidas en la JVM |
| `./gradlew :shared:iosSimulatorArm64Test` | Pruebas compartidas en iOS (requiere Mac) |
| `./gradlew :androidApp:lintDebug` | Android Lint |

## Estructura

| Carpeta | Contenido |
|---|---|
| `shared` | Lógica y UI compartidas |
| `androidApp` | App de Android |
| `iosApp` | App de iOS |
| `docs/adr` | Decisiones técnicas |

## Plan

| Versión | Contenido |
|---|---|
| `0.1` | Proyecto, Git, tablero y CI |
| `0.2` | Design system, modo oscuro, navegación e idiomas |
| `0.3` | API, búsqueda y detalle |
| `0.4` | Room, favoritos y offline |
| `0.5` | Pruebas completas y capturas de UI |
| `0.6` | Seguridad, R8 y firma |
| `1.0` | Play interno y TestFlight |
| `1.1`–`2.0` | Backend propio, cuentas y producción |

Consulta [CONTRIBUTING.md](CONTRIBUTING.md) para el flujo de trabajo y [SECURITY.md](SECURITY.md) para reportar vulnerabilidades.
