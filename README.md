# Prueba Técnica - Arquitectura Microservicios (Cliente/Persona) + (Cuenta/Movimientos)

Solución implementada en **2 microservicios** con **Spring Boot**, **JPA/Hibernate**, **Kafka (comunicación asíncrona)** y ejecución completa en **Docker Compose**.

---

## Tecnologías y versiones

- **Java / JDK:** 21
- **Build:** Maven
- **Framework:** Spring Boot (Web + Validation + Data JPA)
- **Base de datos:** PostgreSQL (relacional)
- **Mensajería:** Apache Kafka (event-driven / async)
- **Infra:** Docker + Docker Compose
- **Pruebas:** JUnit 5 / Mockito (y/o integración según proyecto)
- **API Testing:** Postman (colección incluida)

---

## Arquitectura y objetivo

Se separó la solución en dos microservicios:

### 1) customer-service (Cliente/Persona)
- Expone CRUD de clientes:
  - `POST /clientes`
  - `GET /clientes`
  - `GET /clientes/{id}`
  - `PUT /clientes/{id}`
  - `DELETE /clientes/{id}`

Modelo:
- `Cliente` **hereda** de `Persona` (como indica el enunciado).

### 2) account-service (Cuenta/Movimientos)
- Expone:
  - Cuentas (CRU):
    - `POST /cuentas`
    - `GET /cuentas/{numeroCuenta}`
    - `GET /cuentas?cliente={clienteId}`
    - `PUT /cuentas/{numeroCuenta}`
  - Movimientos (CRU):
    - `POST /movimientos`
    - `GET /movimientos/{id}`
    - `GET /movimientos?cuenta={numeroCuenta}`
    - `PUT /movimientos/{id}`
  - Reporte estado de cuenta (F4):
    - `GET /reportes?cliente={clienteId}&fecha={YYYY-MM-DD,YYYY-MM-DD}`

---

## Comunicación asíncrona (Kafka)

Para evitar llamadas HTTP entre microservicios, se implementó un patrón **event-driven**:

- **customer-service** publica eventos de cliente en Kafka:
  - `CREATED`, `UPDATED`, `DELETED`

- **account-service** consume esos eventos y mantiene una vista local:
  - tabla `client_view`  
    Esto permite:
  - Validar que el cliente existe al crear una cuenta
  - Generar reportes sin depender del otro microservicio

---

## Puertos y endpoints base

- **customer-service:** `http://localhost:8081`
- **account-service:** `http://localhost:8082`
- **Kafka:** `localhost:9092`
- **PostgreSQL:** `localhost:5432`
  - DB: `bank`
  - user/pass: `bank/bank`

---

## Nota sobre el tamaño del proyecto (carpeta `target/`)

Para evitar exceder el límite de tamaño al subir/comprimir el proyecto, se eliminó la carpeta **`target/`** (artefactos generados por Maven).  
Esta carpeta se regenera automáticamente al compilar.

Para compilar y generar nuevamente el `target/` (incluyendo los `.jar`), ejecutar:

```bash
mvn clean package -DskipTests
```

## Cómo ejecutar en Docker

Levantar todo desde cero (incluye borrar volúmenes y cache de datos).

Nota: esta opción elimina los volúmenes de Docker, incluyendo la data persistida en la base de datos, y vuelve a construir completamente los servicios.
```bash
docker compose down -v
docker compose up -d --build
docker compose ps
```