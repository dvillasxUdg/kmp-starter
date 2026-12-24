# Flujo de trabajo

1. Toma un issue y crea una rama desde `main`: `feat/12-busqueda`, `fix/15-cierre`.
2. Antes de subir, ejecuta:

   ```shell
   ./gradlew ktlintFormat checkTranslations testAndroidHostTest :androidApp:lintProdDebug
   ```

3. Abre un PR con `Closes #12` y un título en formato [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/): `feat(books): agregar búsqueda`.
4. Con el CI en verde, integra con **Squash and merge**. El título del PR queda como mensaje del commit.

## Versiones

La versión vive solo en `version.xcconfig`, y la leen Android e iOS:

- `MARKETING_VERSION`: la que ve el usuario (SemVer).
- `CURRENT_PROJECT_VERSION`: número de build; siempre aumenta.

## Decisiones técnicas

Las decisiones difíciles de revertir se registran en `docs/adr/`.
