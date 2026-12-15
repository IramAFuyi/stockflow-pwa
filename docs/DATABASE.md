# Base de datos

## Motor

PostgreSQL 16 en el entorno local, ejecutado mediante Docker Compose.

La persistencia se implementa mediante Spring Data JPA e Hibernate.

## Entidades actuales

| Tabla | Propósito |
|---|---|
| products | Catálogo y existencias |
| categories | Clasificación de productos |
| departments | Departamentos |
| stock_movements | Historial de entradas y salidas |
| app_users | Usuarios y roles |
| push_subscriptions | Suscripciones a notificaciones |

## Modelo relacional simplificado

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : clasifica
    PRODUCTS ||--o{ STOCK_MOVEMENTS : registra
    DEPARTMENTS o|--o{ STOCK_MOVEMENTS : recibe
    APP_USERS o|--o{ STOCK_MOVEMENTS : realiza
    APP_USERS o|--o{ PUSH_SUBSCRIPTIONS : posee
```

Algunas asociaciones permiten valores nulos para conservar registros históricos.

## Reglas de integridad

- El SKU identifica de manera única un producto.
- Las existencias no pueden ser negativas.
- Las operaciones requieren cantidades válidas.
- Una salida no puede superar las existencias disponibles.
- Los movimientos utilizan identificadores UUID únicos.
- Los movimientos confirmados conservan su historial.
- La modificación del catálogo no debe alterar directamente las existencias.
- Los productos con existencias no pueden desactivarse.

## Línea base local

Fecha: 8 de diciembre de 2026.

| Entidad | Registros |
|---|---:|
| Productos | 28 |
| Categorías | 7 |
| Departamentos | 8 |
| Movimientos | 59 |
| Usuarios | 2 |
| Suscripciones push | 0 |
| Total | 104 |

Estos conteos corresponden al entorno local, no a producción.

## Respaldo y recuperación

Se generó un respaldo en formato personalizado mediante pg_dump.

El respaldo se restauró en una base de datos temporal. Los seis conteos coincidieron con los registros originales.

La validación no incluyó una comparación individual de todos los registros.

La base temporal fue eliminada posteriormente.

## Evolución prevista

Se incorporarán migraciones versionadas mediante Flyway.

Las nuevas entidades propuestas son:

| Entidad | Responsabilidad |
|---|---|
| Client | Información de clientes |
| Location | Almacenes, oficinas y sitios de instalación |
| Asset | Identificación individual de equipos |
| AssetMovement | Historial de movimientos de activos |
| StockByLocation | Existencias por producto y ubicación |

Los nombres y relaciones definitivos se establecerán durante el diseño del nuevo modelo.

## Principios del nuevo inventario

1. Diferenciar existencias por cantidad y activos serializados.
2. Identificar cada activo de manera única.
3. Registrar ubicaciones de origen y destino.
4. Conservar un historial cronológico de cada activo.
5. Permitir instalaciones y devoluciones de clientes.
6. Evitar duplicidades entre existencias y activos individuales.
7. Mantener la integridad mediante transacciones.
8. Registrar al usuario responsable de cada operación.
9. Garantizar que cada activo tenga una ubicación actual consistente con su historial.
10. Evitar modificaciones directas de ubicación fuera de los movimientos autorizados.

## Migraciones

Actualmente Hibernate utiliza ddl-auto=update.

La migración hacia Flyway deberá realizarse sobre una copia de prueba antes de modificar las bases de datos existentes.

El objetivo será utilizar migraciones explícitas y validación del esquema mediante Hibernate.
