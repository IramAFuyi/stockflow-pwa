# ADR-0001: Conservar una arquitectura monolítica modular

## Estado

Aceptado.

## Fecha

2026-12-08.

## Contexto

StockFlow comenzó como una aplicación web progresiva de inventario, desarrollada mediante Spring Boot, Thymeleaf, JavaScript y PostgreSQL.

El proyecto evolucionará hacia la gestión empresarial de activos, clientes, ubicaciones y trazabilidad.

El crecimiento funcional requiere una arquitectura mantenible, pero no existe actualmente una necesidad demostrada de distribuir los componentes en servicios independientes.

## Alternativas consideradas

### Alternativa A: Monolito modular

Conservar una aplicación desplegable, organizando progresivamente el código por dominios y responsabilidades.

### Alternativa B: Microservicios

Separar inventario, usuarios, clientes, activos y notificaciones en servicios desplegables de manera independiente.

### Alternativa C: Frontend y backend independientes

Migrar la interfaz a una SPA independiente, conservando Spring Boot como proveedor de servicios REST.

## Decisión

Se conservará la arquitectura monolítica y se evolucionará progresivamente hacia una organización modular.

También se mantendrá la combinación de Thymeleaf, JavaScript y tecnologías PWA.

## Justificación

- Reduce la complejidad operativa.
- Aprovecha las funcionalidades existentes.
- Facilita las transacciones de inventario.
- Simplifica el despliegue.
- Reduce los costos de infraestructura.
- Permite establecer límites entre dominios antes de distribuirlos.
- Evita una reescritura sin beneficios demostrados.

## Consecuencias positivas

- Menor complejidad de desarrollo.
- Despliegue centralizado.
- Consistencia transaccional más sencilla.
- Aprovechamiento de las pruebas existentes.

## Consecuencias negativas

- Los módulos comparten el mismo proceso.
- El escalamiento inicial se realiza sobre toda la aplicación.
- Existe riesgo de acoplamiento si no se respetan los límites.
- Las nuevas funcionalidades requieren disciplina arquitectónica.

## Estrategia de mitigación

- Definir responsabilidades por dominio.
- Evitar dependencias circulares.
- Mantener contratos explícitos.
- Implementar pruebas de integración.
- Documentar futuras decisiones mediante ADR.
- Revisar la arquitectura conforme crezcan los requisitos.

## Criterios de revisión

La decisión deberá reconsiderarse si aparecen necesidades comprobables de escalamiento independiente, aislamiento de fallos, despliegues independientes o crecimiento de equipos de desarrollo.
