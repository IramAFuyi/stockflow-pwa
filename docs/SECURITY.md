# Seguridad de StockFlow

## Autenticación

La autenticación se implementa mediante Spring Security y sesiones del servidor.

Las contraseñas se almacenan mediante BCrypt, no como texto plano.

## Autorización

| Operación | ADMIN | OPERATOR |
|---|---|---|
| Consultar inventario | Sí | Sí |
| Consultar movimientos | Sí | Sí |
| Registrar entradas y salidas | Sí | Sí |
| Crear productos | Sí | No |
| Editar productos | Sí | No |
| Desactivar productos | Sí | No |
| Gestionar suscripción push propia | Sí | Sí |

Las restricciones se aplican en el servidor, independientemente de la interfaz.

## Protección implementada

- Protección CSRF.
- Content Security Policy.
- Validación de entradas.
- Cookies HttpOnly.
- SameSite=Lax.
- Cookies Secure configurables para HTTPS.
- Expiración de sesiones.
- Restricciones de acceso a endpoints.
- Asociación de movimientos al usuario autenticado.
- Separación del almacenamiento offline por cuenta.
- Validación de propiedad de suscripciones push.
- Restricciones de integridad en PostgreSQL.

## Seguridad offline

El contexto offline tiene una vigencia limitada de 30 minutos.

La separación de IndexedDB por cuenta reduce la mezcla accidental de información entre usuarios.

Sin embargo, el almacenamiento local no está cifrado y no constituye un mecanismo independiente de autenticación.

Todas las operaciones sincronizadas requieren autenticación y validación del servidor.

## Gestión de secretos

Los siguientes valores deben mantenerse fuera del repositorio:

- Contraseñas de PostgreSQL.
- Contraseñas de usuarios.
- Clave privada VAPID.
- Variables privadas de despliegue.

El archivo `.env` se encuentra excluido mediante `.gitignore`.

Nunca deben publicarse respaldos, credenciales o información real de clientes.

## Limitaciones conocidas

- No existe una interfaz de cambio de contraseñas.
- No existe un módulo completo de administración de usuarios.
- No se ha implementado limitación específica de intentos de acceso.
- El almacenamiento offline no está cifrado.
- No se ha completado una auditoría activa de seguridad.

## Mejoras previstas

- Rotación segura de secretos.
- Gestión del ciclo de vida de usuarios.
- Protección frente a intentos repetidos de autenticación.
- Auditoría de acciones administrativas.
- Revisión automatizada de dependencias.
- Pruebas adicionales de autorización.
- Políticas de recuperación de datos.

## Reporte de vulnerabilidades

Evitar publicar credenciales o información sensible en issues públicos.

Las vulnerabilidades deben comunicarse de manera privada al responsable del proyecto.

## Gestion automatizada de dependencias

StockFlow utiliza Dependabot para revisar actualizaciones de
dependencias de Maven y GitHub Actions.

La configuracion se encuentra en .github/dependabot.yml.

Las actualizaciones se revisan semanalmente y se proponen
mediante Pull Requests.

Antes de integrar una actualizacion se debera:

1. Revisar los cambios de la dependencia.
2. Verificar la compatibilidad.
3. Ejecutar el pipeline de integracion continua.
4. Revisar posibles regresiones.
5. Aprobar manualmente la integracion.

No se habilita la integracion automatica de dependencias.

