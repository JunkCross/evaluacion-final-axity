# Análisis y requerimientos

## 1. Descripción de la funcionalidad

El sistema permite a los empleados de una empresa de renta de autos:

- Iniciar sesión con su número de empleado y contraseña (JWT).
- Registrar, editar, buscar y eliminar clientes.
- Registrar, editar y eliminar vehículos, asignándoles una categoría (Económico, Sedán, SUV) y una tarifa diaria.
- Cambiar el estado de un vehículo a MANTENIMIENTO cuando tiene una falla mecánica, y regresarlo a DISPONIBLE cuando se repara.
- Registrar una renta seleccionando cliente, vehículo disponible y periodo. Al momento de rentar se muestra el estado actual del vehículo y sus observaciones.
- Registrar la devolución, indicando en qué estado se recibe el vehículo (disponible o con falla).
- Consultar reportes: rentas realizadas en un periodo, rentas activas y disponibilidad de vehículos.

## 2. Actores

| Actor | Descripción |
|---|---|
| Empleado (EMPLOYEE) | Único rol. Puede usar todas las funciones del sistema. |
| Cliente | No usa el sistema, es atendido de forma presencial por el empleado. |

## 3. Requerimientos funcionales

| ID | Requerimiento |
|---|---|
| RF01 | El empleado debe autenticarse con número de empleado y contraseña. El sistema regresa un token JWT. |
| RF02 | Todos los endpoints (excepto login) requieren token válido con rol EMPLOYEE. |
| RF03 | Alta, consulta, edición, búsqueda por nombre y baja de clientes (nombre completo, dirección, fecha de nacimiento y teléfono). |
| RF04 | Alta, consulta, edición y baja de vehículos (placa, marca, modelo, año, color, asientos, transmisión, categoría, tarifa, estado y observaciones). |
| RF05 | Consultar las categorías de vehículos con su tarifa base. |
| RF06 | Cambiar el estado de un vehículo entre DISPONIBLE y MANTENIMIENTO. |
| RF07 | Consultar los vehículos disponibles. |
| RF08 | Registrar una renta relacionando cliente, vehículo, empleado y periodo; calcular el total estimado. |
| RF09 | Mostrar el estado actual del vehículo al iniciar la renta. |
| RF10 | Registrar la devolución, calcular el total final y actualizar el estado del vehículo. |
| RF11 | Listar rentas y filtrarlas por estado (ACTIVA / FINALIZADA). |
| RF12 | Reporte de rentas realizadas por rango de fechas con monto total. |
| RF13 | Reporte de rentas activas. |
| RF14 | Reporte de disponibilidad de vehículos (totales por estado y lista de disponibles). |

## 4. Requerimientos no funcionales

| ID | Requerimiento |
|---|---|
| RNF01 | Backend en Java 21 + Spring Boot + Maven. |
| RNF02 | Frontend en Angular. |
| RNF03 | Base de datos PostgreSQL 17 ejecutada con Docker. |
| RNF04 | Contraseñas guardadas con BCrypt. |
| RNF05 | Token JWT con expiración (8 horas). |
| RNF06 | Manejo centralizado de errores con respuestas JSON uniformes. |
| RNF07 | Validación de datos de entrada en backend (Bean Validation) y frontend. |
| RNF08 | Pruebas unitarias de la lógica de negocio. |
| RNF09 | Ejecución completamente local. |

## 5. Reglas de negocio

| ID | Regla |
|---|---|
| RN01 | Solo se puede rentar un vehículo en estado DISPONIBLE. |
| RN02 | Mientras una renta está activa el vehículo queda en estado RENTADO y no puede asignarse a otra renta. |
| RN03 | Un vehículo en MANTENIMIENTO (falla mecánica) no está disponible para rentar. |
| RN04 | La fecha de inicio no puede ser anterior a hoy y la fecha de fin debe ser igual o mayor a la de inicio. |
| RN05 | Una renta no puede durar más de 30 días (parámetro `app.business.max-rental-days`). |
| RN06 | El cobro es por día; si se devuelve el mismo día se cobra 1 día mínimo. |
| RN07 | Total estimado = días(inicio, fin) x tarifa. Total final = días(inicio, devolución) x tarifa. |
| RN08 | La tarifa se toma del vehículo al momento de rentar; si al crear el vehículo no se captura, se usa la de su categoría. |
| RN09 | Al devolver, el vehículo queda DISPONIBLE o MANTENIMIENTO (si presenta falla). |
| RN10 | El estado RENTADO solo lo asigna el sistema; no se puede cambiar manualmente el estado de un vehículo rentado. |
| RN11 | El cliente debe ser mayor de edad (18 años, parámetro `app.business.customer-min-age`). |
| RN12 | El teléfono debe tener 10 dígitos. |
| RN13 | La placa de un vehículo es única. |
| RN14 | No se puede eliminar un cliente o vehículo que tenga rentas registradas. |
| RN15 | No se puede devolver una renta que ya está finalizada. |
| RN16 | Debe existir al menos un empleado en la base de datos (se cargan en el DML). |

## 6. Endpoints REST

| Método | URL | Descripción |
|---|---|---|
| POST | /api/auth/login | Login, regresa token |
| GET | /api/customers?search= | Lista/busca clientes |
| GET | /api/customers/{id} | Cliente por id |
| POST | /api/customers | Crear cliente |
| PUT | /api/customers/{id} | Editar cliente |
| DELETE | /api/customers/{id} | Eliminar cliente |
| GET | /api/categories | Categorías |
| GET | /api/vehicles | Lista vehículos |
| GET | /api/vehicles/available | Vehículos disponibles |
| GET | /api/vehicles/{id} | Vehículo por id |
| POST | /api/vehicles | Crear vehículo |
| PUT | /api/vehicles/{id} | Editar vehículo |
| PATCH | /api/vehicles/{id}/status | Cambiar estado |
| DELETE | /api/vehicles/{id} | Eliminar vehículo |
| GET | /api/rentals?status= | Lista rentas |
| GET | /api/rentals/{id} | Renta por id |
| POST | /api/rentals | Registrar renta |
| PUT | /api/rentals/{id}/return | Registrar devolución |
| GET | /api/reports/rentals?from=&to= | Rentas realizadas |
| GET | /api/reports/active-rentals | Rentas activas |
| GET | /api/reports/availability | Disponibilidad |

## 7. Pseudocódigo

### Registrar renta

```
FUNCION registrarRenta(request, numeroEmpleado)
    cliente  <- buscarCliente(request.customerId)   SI NO EXISTE -> error 404
    vehiculo <- buscarVehiculo(request.vehicleId)   SI NO EXISTE -> error 404
    empleado <- buscarEmpleado(numeroEmpleado)

    SI request.inicio < HOY ENTONCES error "inicio no puede ser antes de hoy"
    SI request.fin < request.inicio ENTONCES error "fecha fin invalida"
    SI dias(inicio, fin) > MAX_DIAS ENTONCES error "excede maximo de dias"

    SI vehiculo.estado <> DISPONIBLE ENTONCES
        error "vehiculo no disponible (estado actual)"
    FIN SI

    renta.tarifa <- vehiculo.tarifa
    renta.totalEstimado <- max(dias(inicio, fin), 1) * vehiculo.tarifa
    renta.estado <- ACTIVA
    vehiculo.estado <- RENTADO

    guardar(vehiculo)
    guardar(renta)
    RETORNAR renta
FIN FUNCION
```

### Registrar devolución

```
FUNCION registrarDevolucion(idRenta, request)
    renta <- buscarRenta(idRenta)   SI NO EXISTE -> error 404
    SI renta.estado <> ACTIVA ENTONCES error "la renta ya fue finalizada"
    SI request.estadoVehiculo = RENTADO ENTONCES error "estado invalido"

    fechaDev <- request.fecha SI viene, SI NO HOY
    SI fechaDev < renta.inicio ENTONCES error "fecha de devolucion invalida"

    renta.fechaDevolucion <- fechaDev
    renta.totalFinal <- max(dias(renta.inicio, fechaDev), 1) * renta.tarifa
    renta.estado <- FINALIZADA

    vehiculo <- renta.vehiculo
    vehiculo.estado <- request.estadoVehiculo   // DISPONIBLE o MANTENIMIENTO
    SI request.observaciones no vacio ENTONCES vehiculo.observaciones <- request.observaciones

    guardar(renta); guardar(vehiculo)
    RETORNAR renta
FIN FUNCION
```

### Validación del token (filtro)

```
PARA CADA peticion
    header <- Authorization
    SI header empieza con "Bearer " ENTONCES
        claims <- validarFirmaYExpiracion(token)
        SI claims valido ENTONCES
            autenticar usuario con ROLE_<claims.role>
        FIN SI
    FIN SI
    continuar cadena de filtros
    // Spring Security regresa 401 si la ruta /api/** no tiene usuario autenticado
FIN PARA
```
