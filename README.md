# clientes-cuentas-microservicio

## Descripción y tecnologías

Microservicio REST para la gestión de clientes y sus cuentas bancarias, construido siguiendo arquitectura hexagonal (Ports & Adapters) y enfoque API-First. El servicio persiste los datos en una base de datos H2 en memoria precargada al arranque, resuelve los filtros y agregaciones directamente en base de datos para evitar sobrecarga en memoria y expone respuestas de error estandarizadas conforme a RFC 9457 (`application/problem+json`).

Tecnologías principales:

- Java 21 (Records, sealed classes, Streams y Optional)
- Spring Boot 3.4 (Spring Web, Spring Data JPA, Jakarta Validation)
- Maven y Maven Wrapper
- H2 Database (en memoria con consola web)
- OpenAPI 3.0.3, OpenAPI Generator Maven Plugin y SpringDoc OpenAPI (Swagger UI)
- Lombok
- JUnit 5, Mockito y Spring Boot Test (MockMvc)

## Arquitectura del proyecto

El código se organiza en tres capas con separación estricta de responsabilidades. El paquete `domain` está completamente aislado y no contiene ninguna dependencia de Spring, JPA ni Jakarta Persistence.

```text
src/main/java/com/clientescuentas
├── Application.java
├── domain
│   ├── model           # Modelos inmutables (Cliente, CuentaBancaria, TipoCuenta)
│   ├── exception       # Jerarquía sellada de excepciones de dominio
│   └── ports
│       ├── in          # Casos de uso y comandos (ConsultarClientesUseCase, GestionarCuentasUseCase)
│       └── out         # Puertos de persistencia (ClienteRepositoryPort, CuentaBancariaRepositoryPort)
├── application
│   └── service         # Implementación de casos de uso y gestión transaccional
└── infrastructure
    ├── adapter
    │   ├── in/rest     # Controladores REST, mappers y manejador global de errores (ProblemDetail)
    │   └── out/persistence # Entidades JPA, repositorios Spring Data, mappers y adaptadores
    └── config          # Configuración de beans de infraestructura (Clock)
```

### Enfoque API-First y generación de código

El contrato REST se define en `src/main/resources/openapi/clientes-cuentas-api.yaml`. El archivo `pom.xml` incluye el perfil `openapi-codegen`, que se activa automáticamente al detectar dicho archivo durante la fase `generate-sources` de Maven y ejecuta `openapi-generator-maven-plugin` para generar en `target/generated-sources/openapi`:

- Interfaces de controlador en `com.clientescuentas.infrastructure.adapter.in.rest.api` (`ClientesApi`, `CuentasApi`), implementadas directamente por `ClientesController` y `CuentasController`.
- DTOs con anotaciones de Jakarta Bean Validation y OpenAPI en `com.clientescuentas.infrastructure.adapter.in.rest.dto`.

### Consideraciones de persistencia y rendimiento

- Todas las consultas de lectura utilizan `@Transactional(readOnly = true)` y `spring.jpa.open-in-view=false`.
- La relación 1:N entre clientes y cuentas se carga mediante `LEFT JOIN FETCH` / `JOIN FETCH` para evitar consultas N+1.
- El filtrado por mayoría de edad se resuelve en SQL por fecha límite (`fecha_nacimiento <= :fechaNacimientoMaxima`) apoyado en índice, y el filtrado por saldo total utiliza agregación en base de datos (`GROUP BY` + `HAVING SUM(cb.total) > :cantidadMinima`).

## Requisitos previos y ejecución

Requisitos previos:

- JDK 21 instalado y configurado en `JAVA_HOME`.

No es necesario tener Maven instalado en el sistema; se incluye Maven Wrapper en el repositorio.

Arranque en Linux / macOS:

```bash
./mvnw spring-boot:run
```

Arranque en Windows (PowerShell o CMD):

```powershell
.\mvnw.cmd spring-boot:run
```

Al iniciar la aplicación en el puerto `8080`, se cargan automáticamente los datos iniciales definidos en `src/main/resources/data.sql` (5 clientes y 7 cuentas bancarias).

Recursos locales disponibles:

- Documentación interactiva Swagger UI: `http://localhost:8080/swagger-ui.html`
- Especificación OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Consola web H2: `http://localhost:8080/h2-console`
  - **JDBC URL**: `jdbc:h2:mem:clientes_cuentas_db`
  - **User Name**: `sa`
  - **Password**: *(dejar vacío)*

## Ejecución de tests

El proyecto cuenta con tests unitarios de la capa de aplicación (JUnit 5 + Mockito) y tests de integración REST sobre H2 (`@SpringBootTest` + `MockMvc` con rollback transaccional por test).

Linux / macOS:

```bash
./mvnw clean test
```

Windows:

```powershell
.\mvnw.cmd clean test
```

## Endpoints disponibles y ejemplos de uso

| Método | Ruta | Descripción | Códigos HTTP |
| --- | --- | --- | --- |
| `GET` | `/clientes` | Devuelve todos los clientes con sus cuentas bancarias asociadas | `200` |
| `GET` | `/clientes/mayores-de-edad` | Devuelve los clientes cuya edad es mayor o igual a 18 años | `200` |
| `GET` | `/clientes/con-cuenta-superior-a/{cantidad}` | Devuelve los clientes cuya suma total de cuentas supera estrictamente `cantidad` | `200`, `400` |
| `GET` | `/clientes/{dni}` | Devuelve el cliente correspondiente al DNI indicado junto con sus cuentas | `200`, `400`, `404` |
| `POST` | `/cuentas` | Da de alta una cuenta bancaria; si el cliente no existe, se crea automáticamente | `201`, `400` |
| `PUT` | `/cuentas/{idCuenta}` | Actualiza el saldo total de la cuenta bancaria indicada | `200`, `400`, `404` |

### Ejemplos de peticiones con `curl`

Obtener todos los clientes con sus cuentas:

```bash
curl -X GET http://localhost:8080/clientes
```

Obtener clientes mayores de 18 años (excluye a `33333333C` de los datos iniciales):

```bash
curl -X GET http://localhost:8080/clientes/mayores-de-edad
```

Obtener clientes cuya suma total de cuentas supera `100000` (devuelve `11111111A` con `170000` y `55555555E` con `120000`):

```bash
curl -X GET http://localhost:8080/clientes/con-cuenta-superior-a/100000
```

Consultar un cliente concreto por DNI:

```bash
curl -X GET http://localhost:8080/clientes/22222222B
```

Dar de alta una nueva cuenta bancaria para un cliente existente (`11111111A`):

```bash
curl -X POST http://localhost:8080/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "dniCliente": "11111111A",
    "tipoCuenta": "NORMAL",
    "total": 50000
  }'
```

Dar de alta una nueva cuenta bancaria creando el cliente automáticamente si el DNI no existe (`99999999Z`):

```bash
curl -X POST http://localhost:8080/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "dniCliente": "99999999Z",
    "tipoCuenta": "PREMIUM",
    "total": 250000
  }'
```

Actualizar el saldo total de la cuenta con `id = 1`:

```bash
curl -X PUT http://localhost:8080/cuentas/1 \
  -H "Content-Type: application/json" \
  -d '{
    "total": 180000
  }'
```