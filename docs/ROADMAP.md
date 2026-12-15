# Roadmap de StockFlow

## Visión

Evolucionar StockFlow desde un sistema de inventario por cantidades hacia una plataforma empresarial de gestión de inventarios y activos tecnológicos, con trazabilidad, ubicaciones y funcionamiento offline.

## v1.0.0 — Versión base

- [x] Inventario por SKU.
- [x] Entradas y salidas.
- [x] Historial de movimientos.
- [x] Autenticación y autorización.
- [x] Almacenamiento offline.
- [x] Sincronización e idempotencia.
- [x] Geolocalización.
- [x] Notificaciones Web Push.
- [x] 46 pruebas automatizadas seleccionadas.
- [x] Despliegue inicial mediante HTTPS.
- [x] Respaldo y restauración local verificados por conteos.

## Etapa 1 — Profesionalización

- [ ] Documentación bilingüe.
- [ ] Registro de decisiones arquitectónicas.
- [ ] Publicación de releases.
- [ ] Rotación de credenciales expuestas.
- [ ] Integración continua mediante GitHub Actions.
- [ ] Revisión de dependencias.

## Etapa 2 — Arquitectura y calidad

- [ ] Migraciones de PostgreSQL mediante Flyway.
- [ ] Pruebas de integración con Testcontainers.
- [ ] Pruebas end-to-end.
- [ ] Documentación OpenAPI.
- [ ] Paginación del lado del servidor.
- [ ] Optimización de consultas e índices.
- [ ] Métricas de rendimiento y disponibilidad.

## Etapa 3 — Clientes y ubicaciones

- [ ] Catálogo de clientes.
- [ ] Sucursales de clientes.
- [ ] Almacenes y ubicaciones internas.
- [ ] Existencias por ubicación.
- [ ] Transferencias entre ubicaciones.
- [ ] Validación de existencias disponibles.

## Etapa 4 — Activos y trazabilidad

- [ ] Diferenciación de consumibles y activos serializados.
- [ ] Registro individual de equipos.
- [ ] Números de serie e identificadores únicos.
- [ ] Instalaciones en clientes.
- [ ] Devoluciones y préstamos.
- [ ] Mantenimiento y bajas.
- [ ] Consulta de ubicación actual.
- [ ] Línea de tiempo por activo.
- [ ] Historial de responsables y movimientos.

## Etapa 5 — Identificación QR

- [ ] Generación de códigos QR.
- [ ] Etiquetas imprimibles.
- [ ] Escaneo mediante la cámara.
- [ ] Consulta rápida de activos.
- [ ] Registro de movimientos desde el escáner.
- [ ] Alternativa mediante búsqueda manual.

## Etapa 6 — Administración y reportes

- [ ] Administración de usuarios.
- [ ] Cambio de contraseñas.
- [ ] Auditoría de acciones administrativas.
- [ ] Filtros avanzados.
- [ ] Exportación de reportes.
- [ ] Dashboard analítico.

## Etapa 7 — PWA avanzada

- [ ] Detección de disponibilidad real del servidor.
- [ ] Sincronización incremental.
- [ ] Reintentos progresivos.
- [ ] Gestión de sesiones expiradas.
- [ ] Operaciones offline sobre activos.
- [ ] Pruebas automatizadas de conflictos y desconexiones.

## Etapa 8 — Presentación profesional

- [ ] Rediseño de interfaz.
- [ ] Accesibilidad y experiencia móvil.
- [ ] Demostración pública con datos ficticios.
- [ ] Capturas y video demostrativo.
- [ ] Caso de estudio para portafolio.

## Criterios de desarrollo

Cada funcionalidad deberá incluir:

1. Reglas de negocio definidas.
2. Diseño técnico.
3. Implementación en una rama independiente.
4. Pruebas y validaciones.
5. Documentación actualizada.
6. Integración controlada a main.

El versionamiento seguirá SemVer. Las fechas y versiones futuras se determinarán conforme avance el desarrollo.
