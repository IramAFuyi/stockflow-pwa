# Arquitectura de StockFlow

## Arquitectura actual

StockFlow utiliza una arquitectura monolítica organizada por capas, con renderizado híbrido SSR y CSR.

Spring Boot concentra la lógica de negocio, persistencia, seguridad y exposición de servicios REST. Thymeleaf genera las vistas iniciales y JavaScript proporciona interactividad y capacidades offline.

## Diagrama de arquitectura

```mermaid
flowchart TD
    U[Navegador / PWA]
    U --> SW[Service Worker]
    SW --> CS[(Cache Storage)]
    U --> IDB[(IndexedDB)]
    U --> SEC[Spring Security]
    SEC --> SSR[Controladores SSR]
    SEC --> API[Controladores REST]
    SSR --> TH[Thymeleaf]
    SSR --> SER[Capa de servicios]
    API --> SER
    SER --> REP[Repositorios JPA]
    REP --> DB[(PostgreSQL)]
    IDB -->|Sincronizacion| API
    SER --> PUSH[Web Push]
    PUSH --> SW
```

## Organización del backend

| Paquete | Responsabilidad |
|---|---|
| config | Seguridad, configuración e inicializadores |
| controller | Controladores SSR y REST |
| dto | Contratos de entrada y salida |
| model | Entidades y enumeraciones |
| repository | Acceso a PostgreSQL |
| service | Reglas de negocio |
| event | Eventos y alertas de inventario |

## Organización del frontend

- templates: vistas Thymeleaf.
- static/css: estilos.
- static/js: lógica del navegador.
- manifest.json: configuración de instalación.
- sw.js: Service Worker.
- app-shell.html: interfaz disponible offline.
- offline.html: página alternativa sin conexión.

## Estrategia de renderizado

SSR genera el dashboard y el historial de movimientos.

CSR actualiza formularios, indicadores y resultados sin depender de recargas completas.

## Almacenamiento offline

IndexedDB conserva información por cuenta, incluyendo productos, departamentos y movimientos pendientes.

Cache Storage conserva recursos estáticos y el App Shell.

El Service Worker no almacena respuestas privadas de la API ni operaciones de escritura.

## Flujo de sincronización

```mermaid
sequenceDiagram
    actor U as Usuario
    participant P as PWA
    participant I as IndexedDB
    participant A as API REST
    participant D as PostgreSQL

    U->>P: Registrar movimiento
    P->>I: Guardar operacion con UUID
    Note over I: Operacion pendiente
    P->>A: Sincronizar al recuperar conexion
    A->>D: Validar y registrar transaccion
    D-->>A: Resultado confirmado
    A-->>P: Respuesta
    P->>I: Retirar operacion confirmada
```

La sincronización utiliza una cola FIFO. Los conflictos detienen el procesamiento hasta que sean resueltos.

El UUID evita duplicar operaciones válidas previamente registradas cuando se reintenta una solicitud.

## Concurrencia

Los movimientos utilizan transacciones y mecanismos de bloqueo para proteger las existencias frente a operaciones simultáneas.

PostgreSQL constituye la fuente de verdad. Las existencias offline son estimaciones hasta que el servidor confirme los movimientos.

## Evolución arquitectónica

Se evolucionará progresivamente hacia un monolito modular con los siguientes dominios:

- Inventario.
- Clientes.
- Ubicaciones.
- Activos serializados.
- Trazabilidad.
- Identificación QR.
- Usuarios y auditoría.
- Reportes.

No se contempla migrar a microservicios sin una necesidad técnica justificada.

Consultar el ADR-0001 para conocer la justificación de esta decisión.
