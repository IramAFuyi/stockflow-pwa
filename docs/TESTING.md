# Estrategia de pruebas

## Herramientas

- JUnit.
- Mockito.
- MockMvc.
- Maven Surefire.
- Lighthouse.
- OWASP ZAP.

## Pruebas automatizadas

Última ejecución verificada: 8 de diciembre de 2026.

| Clase | Pruebas | Aprobadas |
|---|---:|---:|
| ProductServiceTest | 8 | 8 |
| StockMovementServiceTest | 10 | 10 |
| CustomUserDetailsServiceTest | 4 | 4 |
| WebPushServiceTest | 9 | 9 |
| AccountBindingFilterTest | 6 | 6 |
| SecurityConfigTest | 9 | 9 |
| Total | 46 | 46 |

## Ejecución

```powershell
.\mvnw.cmd clean "-Dtest=ProductServiceTest,StockMovementServiceTest,CustomUserDetailsServiceTest,WebPushServiceTest,AccountBindingFilterTest,SecurityConfigTest" test
```

Resultado registrado:

- Pruebas ejecutadas: 46.
- Fallos: 0.
- Errores: 0.
- Pruebas omitidas: 0.
- Tiempo total de Maven: 38.934 segundos.
- Resultado: BUILD SUCCESS.

Los reportes de ejecución se generan en `target/surefire-reports`.

La suite seleccionada no incluye StockflowApplicationTests, que carga el contexto completo de Spring.

## Validaciones funcionales

Durante el desarrollo se realizaron comprobaciones manuales de:

- Inicio y cierre de sesión.
- Autorización por roles.
- Administración de productos.
- Entradas y salidas.
- Instalación PWA.
- Funcionamiento offline.
- Persistencia de operaciones pendientes.
- Sincronización.
- Geolocalización.
- Notificaciones push.
- Resolución de conflictos.

## Rendimiento

Resultados locales obtenidos mediante Lighthouse:

| Vista | Rendimiento | Accesibilidad | Buenas prácticas | SEO |
|---|---:|---:|---:|---:|
| Dashboard escritorio | 100 | 100 | 100 | 100 |
| Dashboard móvil | 97 | 100 | 100 | 100 |
| Movimientos móvil inicial | 62 | 100 | 100 | 90 |
| Movimientos móvil optimizado | 96 | 100 | 100 | 90 |

Se habilitó compresión HTTP y caché de plantillas Thymeleaf.

Estos resultados corresponden a mediciones locales y pueden variar entre ejecuciones.

## Seguridad

Se realizó un análisis pasivo mediante OWASP ZAP.

Se identificó y corrigió la ausencia de Content Security Policy.

En la reevaluación disponible no se observaron alertas altas, medias o bajas atribuibles a StockFlow. Persistieron observaciones informativas.

Esto no demuestra la ausencia total de vulnerabilidades.

## Respaldo y recuperación

El 8 de diciembre de 2026 se verificó la restauración de un respaldo local de PostgreSQL en una base de datos independiente.

Los conteos de las seis tablas coincidieron con la base de datos original.

## Pruebas futuras

- [ ] Integración con PostgreSQL mediante Testcontainers.
- [ ] Pruebas de migraciones Flyway.
- [ ] Pruebas de concurrencia sobre una base de datos real.
- [ ] Pruebas end-to-end mediante Playwright.
- [ ] Pruebas de desconexión y recuperación.
- [ ] Pruebas de trazabilidad de activos.
- [ ] Pruebas de transferencias entre ubicaciones.
- [ ] Auditoría activa en un entorno aislado.
- [ ] Medición de cobertura de código.
- [ ] Integración continua mediante GitHub Actions.

## Cobertura de codigo con JaCoCo

Linea base: 14 de diciembre de 2026.

| Metrica | Cubiertas | Total | Cobertura |
|---|---:|---:|---:|
| Instrucciones | 1687 | 2866 | 58.9% |
| Ramas | 94 | 190 | 49.5% |
| Lineas | 436 | 757 | 57.6% |
| Metodos | 106 | 184 | 57.6% |
| Clases alcanzadas | 22 | 37 | 59.5% |

### Cobertura por paquete

| Paquete | Instrucciones | Ramas |
|---|---:|---:|
| config | 46% | 38% |
| controller | 9% | 0% |
| service | 75% | 61% |
| model | 77% | 100% |
| event | 58% | N/A |
| stockflow | 0% | N/A |
| dto | 99% | 75% |

### Objetivos

- Incrementar la cobertura de controladores REST.
- Ampliar las pruebas de reglas de negocio.
- Validar excepciones y casos limite.
- Implementar pruebas de integracion con PostgreSQL.
- Evitar regresiones durante las siguientes etapas.

La cobertura mide la ejecucion del codigo Java.
No garantiza por si sola la calidad de las pruebas.
No incluye la cobertura de JavaScript.

