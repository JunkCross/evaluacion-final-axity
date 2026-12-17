# Sistema de Renta de Vehículos

Proyecto final de la Academia Java y Python (Axity). Es un sistema web para que los empleados de una empresa de renta de autos puedan administrar clientes, vehículos, rentas y devoluciones, y consultar algunos reportes.

## Herramientas utilizadas

| Herramienta | Versión |
|---|---|
| Java | 21 |
| Maven | 3.9 (mínimo 3.6.3) |
| Spring Boot | 4.2.0 |
| Spring Security + JWT (jjwt) | 0.12.6 |
| Spring Data JPA / Hibernate | la que trae Spring Boot |
| PostgreSQL | 17 (Docker) |
| Docker / Docker Compose | cualquier versión reciente |
| Angular | 22 |
| Node.js | 24 LTS |
| JUnit 5 + Mockito | pruebas unitarias |

## Estructura del repositorio

```
├── compose.yaml          -> base de datos PostgreSQL en Docker
├── database/
│   ├── 01_ddl.sql        -> creación de tablas
│   └── 02_dml.sql        -> datos iniciales (empleados, categorías, clientes, vehículos)
├── backend/              -> API REST con Spring Boot
├── frontend/             -> aplicación Angular
└── docs/
    ├── requerimientos.md -> requerimientos, reglas de negocio, endpoints y pseudocódigo
    └── diagramas.md      -> diagramas (Mermaid)
```

## Instrucciones de configuración

### 1. Levantar la base de datos

Desde la raíz del proyecto:

```bash
docker compose up -d
```

Esto crea un contenedor llamado `java-python-final-project` con PostgreSQL 17 en el puerto 5432 (usuario `postgres`, password `admin123`, base `postgres`).

### 2. Crear las tablas y cargar los datos

Linux / Mac / Git Bash:

```bash
docker exec -i java-python-final-project psql -U postgres -d postgres < database/01_ddl.sql
docker exec -i java-python-final-project psql -U postgres -d postgres < database/02_dml.sql
```

Windows PowerShell:

```powershell
Get-Content database/01_ddl.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
Get-Content database/02_dml.sql | docker exec -i java-python-final-project psql -U postgres -d postgres
```

También se pueden ejecutar los scripts desde DBeaver o pgAdmin.

> Nota: el DDL hace `DROP TABLE IF EXISTS`, así que si se vuelve a correr se borran los datos.

### 3. Configuración del backend

La configuración está en `backend/src/main/resources/application.properties`. Ahí están la conexión a la base, la clave del JWT y los parámetros del negocio:

```properties
app.jwt.expiration-ms=28800000          # 8 horas
app.business.customer-min-age=18        # edad minima del cliente
app.business.max-rental-days=30         # maximo de dias por renta
app.cors.allowed-origin=http://localhost:4200
```

## Forma de ejecución

### Backend

```bash
cd backend
mvn spring-boot:run
```

Queda en `http://localhost:8080`.

Para correr las pruebas unitarias:

```bash
mvn test
```

### Frontend

```bash
cd frontend
npm install
npm start
```

Abrir `http://localhost:4200`.

### Usuarios de prueba

| Número de empleado | Contraseña |
|---|---|
| EMP001 | emp123 |
| EMP002 | emp123 |

## Explicación general del sistema

1. El empleado inicia sesión con su número de empleado. El backend valida la contraseña (BCrypt) y regresa un token JWT.
2. Angular guarda el token y lo manda en cada petición en el header `Authorization: Bearer ...` (interceptor). Si el token expira, regresa al login.
3. **Clientes:** alta, edición, búsqueda y eliminación. Se valida que sea mayor de edad y que el teléfono tenga 10 dígitos.
4. **Vehículos:** cada vehículo tiene categoría (Económico, Sedán, SUV), tarifa por día, estado y observaciones. Los estados son:
   - `DISPONIBLE`: se puede rentar.
   - `RENTADO`: tiene una renta activa (lo pone el sistema).
   - `MANTENIMIENTO`: tiene alguna falla mecánica, no se puede rentar.
5. **Rentas:** se elige el cliente, un vehículo disponible y el periodo. Al seleccionar el vehículo se muestra su estado actual y observaciones, y el total estimado. Al guardar, el vehículo pasa a `RENTADO`.
6. **Devolución:** se registra la fecha y en qué estado se recibe el vehículo (`DISPONIBLE` o `MANTENIMIENTO` si tiene falla). Se calcula el total final con los días reales.
7. **Reportes:** rentas realizadas por rango de fechas (con monto total), rentas activas y disponibilidad de la flotilla.

El detalle de requerimientos y reglas de negocio está en [docs/requerimientos.md](docs/requerimientos.md) y los diagramas en [docs/diagramas.md](docs/diagramas.md).

### Arquitectura

```mermaid
flowchart LR
    U[Empleado] --> A[Angular :4200]
    A -- HTTP + JWT --> F[JwtAuthenticationFilter]
    subgraph Spring Boot :8080
        F --> C[Controllers]
        C --> S[Services]
        S --> R[Repositories JPA]
    end
    R --> DB[(PostgreSQL 17)]
```

## Patrones de diseño y buenas prácticas utilizadas

- **Arquitectura en capas (MVC / Layered):** `controller` → `service` → `repository` → `entity`. Cada capa tiene una sola responsabilidad.
- **DTO (Data Transfer Object):** los controllers reciben y regresan `records` (`CustomerRequest`, `RentalResponse`, etc.) y nunca las entidades JPA directamente.
- **Mapper:** la clase `EntityMapper` convierte entidades a DTOs en un solo lugar.
- **Repository:** interfaces de Spring Data JPA (`RentalRepository`, `VehicleRepository`...) para el acceso a datos.
- **Inyección de dependencias / Inversión de dependencias (SOLID - D):** los controllers dependen de interfaces (`RentalService`, `VehicleService`, `CustomerService`) y no de las implementaciones. Se inyecta por constructor.
- **Single Responsibility (SOLID - S):** el cálculo de días y costo está separado en `RentalCostCalculator`, así se puede probar solo y cambiar la forma de cobro sin tocar el servicio.
- **Chain of Responsibility:** la seguridad usa la cadena de filtros de Spring Security; `JwtAuthenticationFilter` es un eslabón que valida el token y pasa la petición al siguiente.
- **Manejo centralizado de errores:** `GlobalExceptionHandler` (`@RestControllerAdvice`) convierte las excepciones (`BusinessException`, `ResourceNotFoundException`, validaciones) en respuestas JSON con el mismo formato.
- **Singleton:** todos los beans de Spring (services, repositories, filtro) son singleton.
- En Angular: servicios inyectables, **interceptor** para el token y **guard** para proteger las rutas.

```mermaid
classDiagram
    class RentalController
    class RentalService {
        <<interface>>
    }
    class RentalServiceImpl
    class RentalCostCalculator
    class RentalRepository {
        <<interface>>
    }
    class EntityMapper
    RentalController --> RentalService
    RentalService <|.. RentalServiceImpl
    RentalServiceImpl --> RentalRepository
    RentalServiceImpl --> RentalCostCalculator
    RentalServiceImpl ..> EntityMapper
```

## Pasos para probar el aplicativo

1. Levantar la base y correr los scripts (ver arriba).
2. Levantar backend y frontend.
3. Entrar con `EMP001 / emp123`.
4. En **Rentas** aparece una renta activa de ejemplo (Mazda CX-5). Dar clic en *Devolver*, elegir estado y registrar. El vehículo vuelve a estar disponible.
5. Dar clic en *Nueva renta*, seleccionar cliente y vehículo, revisar el estado del vehículo y el total estimado, y registrar.
6. En **Vehículos** probar cambiar un vehículo a *MANTENIMIENTO* y ver que ya no aparece en la lista de disponibles para rentar.
7. Probar las validaciones: cliente menor de edad, fecha de fin menor a la de inicio, placa repetida, eliminar un cliente con rentas, etc.
8. En **Reportes** consultar rentas realizadas por fechas, rentas activas y disponibilidad.

También se pueden probar los endpoints con Postman:

```
POST http://localhost:8080/api/auth/login
{ "employeeNumber": "EMP001", "password": "emp123" }
```

y mandar el token en el header `Authorization: Bearer <token>`.

## Pendientes / limitaciones conocidas

- Solo existe el rol EMPLOYEE (como lo pide el alcance). No hay pantalla para administrar empleados ni categorías, se cargan por el DML.
- No se cobra recargo por entregar tarde; se cobra por los días reales usados.
- Las pruebas son unitarias sobre la capa de servicios (con Mockito); no hay pruebas de integración contra la base de datos.
- No hay paginación en los listados.
