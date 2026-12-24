# 3. Idioma elegido dentro de la app

- **Estado:** aceptada
- **Fecha:** 2026-12-24

## Contexto

El usuario debe poder elegir inglés, español o el idioma del sistema, con el mismo comportamiento en ambas plataformas.

## Decisión

Guardar la elección en DataStore y aplicarla dentro de Compose con `AppLocale`.

## Consecuencias

- El cambio es inmediato y no reinicia la app.
- La elección no aparece en los ajustes de idioma por app de Android ni de iOS.
- Los textos nativos fuera de Compose, como los permisos, pueden seguir otro idioma. Se revisará cuando exista el primero.
