# 2. Backend propio después de la 1.0

- **Estado:** aceptada
- **Fecha:** 2026-12-24

## Contexto

Las apps futuras necesitarán cuentas y sincronización. Firebase no tiene un SDK oficial para KMP.

## Decisión

- Hasta la `1.0` no hay servidor: se consume una API pública.
- Desde la `1.1`, el backend usa Ktor Server y PostgreSQL, en este mismo repositorio y con API versionada (`/v1`).
- El login usa un proveedor de identidad con OpenID Connect. No se programan contraseñas ni criptografía propias.

## Consecuencias

- Hay control total de los datos y se comparte Kotlin entre app y servidor.
- La seguridad, los respaldos y el monitoreo pasan a ser responsabilidad del proyecto.
