# 4. La base local es la única fuente de la UI

- **Estado:** aceptada
- **Fecha:** 2026-12-30

## Contexto

La app debe servir sin internet y, más adelante, sincronizarse con un backend propio.

## Decisión

- La UI solo observa Room 3. La red escribe en la base y nunca llega directo a la pantalla.
- Los datos del usuario (`library`) van separados de la caché (`books`, `searches`).
- Se guardan las últimas 20 búsquedas. Los libros que ya no usa ninguna búsqueda ni la biblioteca se borran.
- La app incluye su propia versión de SQLite, igual en todos los dispositivos.

## Consecuencias

- Las pantallas muestran lo guardado al instante, aunque falle la red.
- `updatedAt` en `library` servirá para sincronizar. Los borrados aún no dejan rastro y habrá que resolverlo entonces.
- La base no está cifrada: hoy no guarda datos sensibles. Se revisará al agregar cuentas.
- Las pruebas de Android usan el SQLite de Robolectric; las de iOS, el incluido en la app.
