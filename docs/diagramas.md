# Diagramas - Sistema de Renta de Vehículos

Los diagramas están hechos en Mermaid. Para pasarlos a Word se pueden pegar en https://mermaid.live y exportar como PNG.

## 1. Diagrama de casos de uso

```mermaid
flowchart LR
    E((Empleado<br/>EMPLOYEE))
    subgraph Sistema de Renta de Vehículos
        UC1([Iniciar sesión])
        UC2([Gestionar clientes])
        UC3([Gestionar vehículos])
        UC4([Cambiar estado del vehículo])
        UC5([Consultar disponibilidad])
        UC6([Registrar renta])
        UC7([Registrar devolución])
        UC8([Consultar reportes])
    end
    E --> UC1
    E --> UC2
    E --> UC3
    E --> UC4
    E --> UC5
    E --> UC6
    E --> UC7
    E --> UC8
    UC6 -. include .-> UC5
    UC7 -. include .-> UC4
```

## 2. Diagrama entidad - relación

```mermaid
erDiagram
    EMPLOYEE {
        bigint id PK
        varchar employee_number UK
        varchar full_name
        date birth_date
        varchar phone
        varchar password
        varchar role
        boolean active
    }
    CUSTOMER {
        bigint id PK
        varchar full_name
        varchar address
        date birth_date
        varchar phone
        timestamp created_at
    }
    CATEGORY {
        bigint id PK
        varchar name UK
        varchar description
        numeric daily_rate
    }
    VEHICLE {
        bigint id PK
        varchar plate UK
        varchar brand
        varchar model
        int vehicle_year
        varchar color
        int seats
        varchar transmission
        numeric daily_rate
        varchar status
        varchar condition_notes
        bigint category_id FK
    }
    RENTAL {
        bigint id PK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        date start_date
        date end_date
        date return_date
        numeric daily_rate
        numeric estimated_total
        numeric final_total
        varchar status
        varchar start_notes
        varchar return_notes
        timestamp created_at
    }
    CATEGORY ||--o{ VEHICLE : clasifica
    CUSTOMER ||--o{ RENTAL : solicita
    VEHICLE ||--o{ RENTAL : "se asigna en"
    EMPLOYEE ||--o{ RENTAL : registra
```

## 3. Diagrama de clases (modelo)

```mermaid
classDiagram
    class Employee {
        -Long id
        -String employeeNumber
        -String fullName
        -LocalDate birthDate
        -String phone
        -String password
        -String role
        -boolean active
    }
    class Customer {
        -Long id
        -String fullName
        -String address
        -LocalDate birthDate
        -String phone
    }
    class Category {
        -Long id
        -String name
        -String description
        -BigDecimal dailyRate
    }
    class Vehicle {
        -Long id
        -String plate
        -String brand
        -String model
        -Integer year
        -String color
        -Integer seats
        -String transmission
        -BigDecimal dailyRate
        -VehicleStatus status
        -String conditionNotes
        +isAvailable() boolean
    }
    class Rental {
        -Long id
        -LocalDate startDate
        -LocalDate endDate
        -LocalDate returnDate
        -BigDecimal dailyRate
        -BigDecimal estimatedTotal
        -BigDecimal finalTotal
        -RentalStatus status
        -String startNotes
        -String returnNotes
    }
    class VehicleStatus {
        <<enumeration>>
        DISPONIBLE
        RENTADO
        MANTENIMIENTO
    }
    class RentalStatus {
        <<enumeration>>
        ACTIVA
        FINALIZADA
    }
    Category "1" --> "*" Vehicle
    Customer "1" --> "*" Rental
    Vehicle "1" --> "*" Rental
    Employee "1" --> "*" Rental
    Vehicle ..> VehicleStatus
    Rental ..> RentalStatus
```

## 4. Diagrama de clases (capas del backend)

```mermaid
classDiagram
    class RentalController {
        +findAll(status)
        +findById(id)
        +create(RentalRequest, Authentication)
        +registerReturn(id, ReturnRequest)
    }
    class RentalService {
        <<interface>>
        +findAll(status) List~RentalResponse~
        +findById(id) RentalResponse
        +create(RentalRequest, employeeNumber) RentalResponse
        +registerReturn(id, ReturnRequest) RentalResponse
    }
    class RentalServiceImpl {
        -RentalRepository rentalRepository
        -VehicleRepository vehicleRepository
        -CustomerRepository customerRepository
        -EmployeeRepository employeeRepository
        -RentalCostCalculator costCalculator
        -int maxRentalDays
        -validateDates(start, end)
    }
    class RentalCostCalculator {
        +calculateDays(start, end) long
        +calculateTotal(start, end, rate) BigDecimal
    }
    class RentalRepository {
        <<interface>>
    }
    class VehicleRepository {
        <<interface>>
    }
    class EntityMapper {
        +toResponse(Rental)$ RentalResponse
        +toResponse(Vehicle)$ VehicleResponse
        +toResponse(Customer)$ CustomerResponse
    }
    class GlobalExceptionHandler {
        +handleNotFound()
        +handleBusiness()
        +handleValidation()
    }
    RentalController --> RentalService
    RentalService <|.. RentalServiceImpl
    RentalServiceImpl --> RentalRepository
    RentalServiceImpl --> VehicleRepository
    RentalServiceImpl --> RentalCostCalculator
    RentalServiceImpl ..> EntityMapper
```

## 5. Arquitectura general

```mermaid
flowchart LR
    U[Empleado] --> A[Frontend Angular<br/>localhost:4200]
    A -- HTTP + JWT --> F[JwtAuthenticationFilter]
    subgraph Backend Spring Boot :8080
        F --> C[Controllers]
        C --> S[Services<br/>reglas de negocio]
        S --> R[Repositories<br/>Spring Data JPA]
        C -. errores .-> H[GlobalExceptionHandler]
    end
    R --> DB[(PostgreSQL 17<br/>Docker)]
```

## 6. Secuencia - Inicio de sesión (JWT)

```mermaid
sequenceDiagram
    actor E as Empleado
    participant FE as Angular
    participant AC as AuthController
    participant AS as AuthService
    participant ER as EmployeeRepository
    participant JS as JwtService

    E->>FE: número de empleado y contraseña
    FE->>AC: POST /api/auth/login
    AC->>AS: login(request)
    AS->>ER: findByEmployeeNumber()
    ER-->>AS: Employee
    AS->>AS: passwordEncoder.matches()
    alt credenciales correctas
        AS->>JS: generateToken(employeeNumber, role)
        JS-->>AS: token
        AS-->>AC: LoginResponse
        AC-->>FE: 200 {token, fullName}
        FE->>FE: guarda token en localStorage
    else credenciales incorrectas
        AS-->>AC: InvalidCredentialsException
        AC-->>FE: 401 Usuario o contraseña incorrectos
    end
```

## 7. Secuencia - Registrar renta

```mermaid
sequenceDiagram
    actor E as Empleado
    participant FE as Angular
    participant RC as RentalController
    participant RS as RentalServiceImpl
    participant VR as VehicleRepository
    participant RR as RentalRepository

    E->>FE: selecciona cliente, vehículo y fechas
    FE->>RC: POST /api/rentals (Bearer token)
    RC->>RS: create(request, employeeNumber)
    RS->>VR: findById(vehicleId)
    VR-->>RS: Vehicle
    RS->>RS: validar fechas y máximo de días
    alt vehículo DISPONIBLE
        RS->>RS: calcular total estimado
        RS->>VR: save(vehicle status=RENTADO)
        RS->>RR: save(rental status=ACTIVA)
        RS-->>RC: RentalResponse
        RC-->>FE: 201 Created
    else no disponible
        RS-->>RC: BusinessException
        RC-->>FE: 400 vehículo no disponible
    end
```

## 8. Secuencia - Registrar devolución

```mermaid
sequenceDiagram
    actor E as Empleado
    participant FE as Angular
    participant RC as RentalController
    participant RS as RentalServiceImpl
    participant RR as RentalRepository
    participant VR as VehicleRepository

    E->>FE: fecha de devolución y estado del vehículo
    FE->>RC: PUT /api/rentals/{id}/return
    RC->>RS: registerReturn(id, request)
    RS->>RR: findById(id)
    RR-->>RS: Rental
    alt renta ACTIVA
        RS->>RS: calcular total final
        RS->>RR: save(rental status=FINALIZADA)
        RS->>VR: save(vehicle status=DISPONIBLE o MANTENIMIENTO)
        RC-->>FE: 200 OK
    else ya finalizada
        RC-->>FE: 400 La renta ya fue finalizada
    end
```

## 9. Diagrama de estados del vehículo

```mermaid
stateDiagram-v2
    [*] --> DISPONIBLE: alta del vehículo
    DISPONIBLE --> RENTADO: registrar renta
    RENTADO --> DISPONIBLE: devolución sin fallas
    RENTADO --> MANTENIMIENTO: devolución con falla
    DISPONIBLE --> MANTENIMIENTO: se detecta falla
    MANTENIMIENTO --> DISPONIBLE: reparado
```

## 10. Diagrama de actividad - flujo de renta

```mermaid
flowchart TD
    A([Inicio]) --> B[Cliente llega a sucursal]
    B --> C{¿Cliente registrado?}
    C -- No --> D[Registrar cliente]
    D --> E
    C -- Sí --> E[Consultar vehículos disponibles]
    E --> F{¿Hay vehículo disponible?}
    F -- No --> G([Fin - no se renta])
    F -- Sí --> H[Seleccionar vehículo y ver su estado actual]
    H --> I[Capturar fechas de inicio y fin]
    I --> J{¿Fechas válidas?}
    J -- No --> I
    J -- Sí --> K[Registrar renta - vehículo pasa a RENTADO]
    K --> L[...periodo de renta...]
    L --> M[Cliente devuelve el vehículo]
    M --> N[Revisar vehículo]
    N --> O{¿Tiene falla?}
    O -- Sí --> P[Estado MANTENIMIENTO]
    O -- No --> Q[Estado DISPONIBLE]
    P --> R[Calcular total y finalizar renta]
    Q --> R
    R --> S([Fin])
```
