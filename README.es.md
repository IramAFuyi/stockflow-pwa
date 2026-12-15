# StockFlow

**Sistema de gestión de inventarios tecnológicos con funcionamiento sin conexión.**

[English](README.md) | [Demostración](https://stockflow-pwa-production.up.railway.app/) | [Roadmap](docs/ROADMAP.md)

## Descripción

StockFlow es una aplicación web progresiva (PWA) orientada al control de equipos, consumibles y operaciones de inventario de tecnologías de la información.

Combina renderizado del lado del servidor, componentes interactivos, almacenamiento local persistente, sincronización de operaciones y seguridad basada en roles.

El proyecto evoluciona hacia un sistema empresarial de gestión de activos tecnológicos con trazabilidad individual, instalaciones en clientes, ubicaciones y códigos QR.

## Funcionalidades implementadas

- Administración de productos y consulta de categorías.
- Control de entradas y salidas.
- Historial de movimientos por usuario.
- Alertas de existencias mínimas.
- Roles de administrador y operador.
- Instalación como PWA.
- Almacenamiento offline mediante IndexedDB.
- Sincronización de movimientos pendientes.
- Gestión de conflictos e idempotencia mediante UUID.
- Geolocalización opcional.
- Notificaciones Web Push.
- Protección frente a actualizaciones concurrentes de existencias.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Backend | Java 25 y Spring Boot |
| Frontend | Thymeleaf, HTML, CSS y JavaScript |
| Base de datos | PostgreSQL 16 |
| Persistencia | Spring Data JPA e Hibernate |
| Seguridad | Spring Security y BCrypt |
| PWA | Service Worker, IndexedDB y Cache Storage |
| Pruebas | JUnit, Mockito y MockMvc |
| Infraestructura | Docker Compose y Railway |

## Instalación

Consulta la [guía de instalación y despliegue](docs/DEPLOYMENT.md).

## Calidad de software

El 8 de diciembre de 2026 se ejecutaron satisfactoriamente las 46 pruebas automatizadas seleccionadas, sin fallos ni errores.

También se verificó la restauración de un respaldo local de PostgreSQL mediante la comparación de los conteos de sus seis tablas.

Consulta los detalles en [TESTING.md](docs/TESTING.md).

## Próximas funcionalidades

- Gestión de clientes y ubicaciones.
- Activos identificados por número de serie.
- Instalaciones y devoluciones.
- Existencias por ubicación.
- Línea de tiempo de cada activo.
- Generación y escaneo de códigos QR.
- Administración de usuarios.
- Reportes y análisis de inventario.
- Integración continua y pruebas de integración.

## Documentación

- [Arquitectura](docs/ARCHITECTURE.md)
- [Base de datos](docs/DATABASE.md)
- [Roadmap](docs/ROADMAP.md)
- [Pruebas](docs/TESTING.md)
- [Seguridad](docs/SECURITY.md)
- [Despliegue](docs/DEPLOYMENT.md)
- [Decisiones arquitectónicas](docs/adr/)
- [Historial de versiones](CHANGELOG.md)

## Autor

Iram Alvarez — Desarrollo Full-Stack e Ingeniería de Software.

[GitHub](https://github.com/IramAFuyi)

