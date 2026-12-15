# Instalación y despliegue

## Requisitos

- JDK 25.
- Git.
- Docker Desktop.
- Docker Compose.
- Navegador compatible con PWA.

El proyecto incluye Maven Wrapper.

## Instalación local

```powershell
git clone https://github.com/IramAFuyi/stockflow-pwa.git
cd stockflow-pwa
Copy-Item .env.example .env
```

Editar el archivo `.env` antes de iniciar los servicios.

## Variables de entorno

| Variable | Propósito |
|---|---|
| PORT | Puerto HTTP de Spring Boot |
| DB_URL | URL JDBC de PostgreSQL |
| DB_USER | Usuario de PostgreSQL |
| DB_PASSWORD | Contraseña de PostgreSQL |
| ADMIN_USERNAME | Usuario administrador inicial |
| ADMIN_PASSWORD | Contraseña inicial del administrador |
| ADMIN_FULL_NAME | Nombre del administrador |
| OPERATOR_USERNAME | Usuario operador inicial |
| OPERATOR_PASSWORD | Contraseña inicial del operador |
| OPERATOR_FULL_NAME | Nombre del operador |
| DEMO_DATA | Activación de datos de demostración |
| SECURE_COOKIE | Activación de cookies seguras |
| THYMELEAF_CACHE | Caché de plantillas |
| VAPID_PUBLIC_KEY | Clave pública de notificaciones |
| VAPID_PRIVATE_KEY | Clave privada de notificaciones |
| VAPID_SUBJECT | Contacto asociado a VAPID |

Los usuarios iniciales se crean únicamente cuando no existen.

Modificar sus variables de entorno no cambia las contraseñas de cuentas existentes.

Las contraseñas iniciales deben contener al menos 12 caracteres y no superar 72 bytes UTF-8.

## Base de datos local

```powershell
docker compose up -d
docker compose ps
```

Configuración predeterminada:

- Motor: PostgreSQL 16.
- Contenedor: stockflow-db.
- Puerto local: 5433.
- Base de datos: stockflow_db.
- Usuario: stockflow_user.

URL JDBC local:

```text
jdbc:postgresql://localhost:5433/stockflow_db
```

No eliminar el volumen persistente si se requiere conservar la información.

## Ejecutar la aplicación

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

URL local:

http://localhost:8091/

## Compilar

```powershell
.\mvnw.cmd clean package -DskipTests
```

La omisión de pruebas durante el empaquetado no sustituye su ejecución previa.

## Despliegue en Railway

El despliegue inicial utiliza dos servicios:

1. Aplicación Spring Boot.
2. PostgreSQL.

Ambos deben pertenecer al mismo entorno de Railway.

### Configuración de Spring Boot

```env
RAILPACK_JDK_VERSION=25
PORT=8080
SECURE_COOKIE=true
THYMELEAF_CACHE=true
```

Configurar DB_URL utilizando el dominio privado real del servicio PostgreSQL.

Formato:

```text
jdbc:postgresql://HOST_PRIVADO:5432/BASE_DE_DATOS
```

DB_USER y DB_PASSWORD deben corresponder a las credenciales de PostgreSQL.

No modificar innecesariamente las variables generadas por el servicio de base de datos.

### Compilación de referencia

```bash
chmod +x mvnw
./mvnw clean package -DskipTests
```

### Arranque de referencia

```bash
java -jar target/stockflow-0.0.1-SNAPSHOT.jar
```

### Verificación

- Confirmar la conexión de HikariCP.
- Confirmar el arranque de Spring Boot.
- Verificar el puerto de Tomcat.
- Configurar el dominio HTTPS.
- Comprobar autenticación y operaciones.

## Demostración

https://stockflow-pwa-production.up.railway.app/

La disponibilidad depende del estado del servicio y del plan de alojamiento.

## Incidencias conocidas

Una URL JDBC incompleta impide que Hibernate obtenga los metadatos de PostgreSQL.

Verificar primero el dominio privado, puerto, nombre de base de datos y credenciales.

Un error de dialecto puede ser consecuencia de una conexión fallida, no necesariamente de una configuración incorrecta del dialecto.

## Respaldo

Utilizar pg_dump para generar respaldos y pg_restore para comprobar su recuperación en una base independiente.

Antes de ejecutar migraciones sobre producción debe existir un respaldo recuperable.

## Ejecucion mediante Docker

StockFlow dispone de un Dockerfile multietapa.

La etapa build utiliza Eclipse Temurin JDK 25 y Maven Wrapper
para compilar el codigo fuente y generar un archivo JAR.

La etapa runtime utiliza Eclipse Temurin JRE 25 y recibe
unicamente el JAR generado durante la compilacion.

La aplicacion se ejecuta con un usuario sin privilegios
administrativos.

### Archivos de infraestructura

- Dockerfile: construccion de la imagen.
- .dockerignore: exclusion de secretos y archivos innecesarios.
- compose.yaml: configuracion de PostgreSQL.
- compose.app.yaml: configuracion de Spring Boot.

### Construccion

```powershell
docker compose -f compose.yaml -f compose.app.yaml build app
```

### Arranque

```powershell
docker compose -f compose.yaml -f compose.app.yaml up -d app
```

### Acceso

http://localhost:8092/

### Consultar estado

```powershell
docker compose -f compose.yaml -f compose.app.yaml ps
docker logs --tail 80 stockflow-app
```

### Detener solamente la aplicacion

```powershell
docker compose -f compose.yaml -f compose.app.yaml stop app
```

PostgreSQL conserva sus datos mediante un volumen persistente.

No eliminar el volumen si se requiere conservar el inventario.

### Validacion

Fecha: 15 de diciembre de 2026.

- Construccion inicial exitosa: 205.6 segundos.
- Conexion JDBC interna mediante postgres:5432.
- PostgreSQL 16.15.
- Java 25.0.5.1 dentro del contenedor.
- Nueve pruebas funcionales aprobadas manualmente.

