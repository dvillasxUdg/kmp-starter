# 1. UI compartida con Compose Multiplatform

- **Estado:** aceptada
- **Fecha:** 2026-12-24

## Contexto

La plantilla debe servir para lanzar apps en Android e iOS con una sola persona manteniéndolas.

## Decisión

Compartir lógica y UI con Compose Multiplatform. Cada plataforma conserva solo su punto de entrada:

- `shared`: lógica y UI.
- `androidApp` e `iosApp`: arranque, configuración y firma.

## Consecuencias

- Cada pantalla se escribe una vez.
- Algunos comportamientos pueden sentirse menos nativos en iOS y hay que probarlos ahí.
- Lo específico de cada plataforma se resuelve con `expect`/`actual` o interfaces.
