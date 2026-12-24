# Seguridad

Para reportar una vulnerabilidad, usa **Security → Report a vulnerability** en este repositorio. No abras un issue público.

## Reglas del proyecto

- Ninguna clave, certificado o dato real entra en Git. Las claves del CI van en GitHub Secrets.
- Nada secreto va dentro de la app: cualquier persona puede extraerlo, aun con ofuscación.
- Si una clave se filtra, se **revoca primero**; borrarla del historial no basta.
