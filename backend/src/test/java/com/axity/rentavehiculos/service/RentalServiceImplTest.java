package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.entity.*;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    private RentalServiceImpl service;

    private Customer customer;
    private Vehicle vehicle;
    private Employee employee;

    @BeforeEach
    void setUp() {
        service = new RentalServiceImpl(rentalRepository, vehicleRepository, customerRepository,
                employeeRepository, new RentalCostCalculator(), 30);

        customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Juan Perez");
        customer.setBirthDate(LocalDate.of(1990, 1, 1));

        Category category = new Category();
        category.setId(1L);
        category.setName("Economico");

        vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setPlate("ABC-123");
        vehicle.setBrand("Nissan");
        vehicle.setModel("March");
        vehicle.setYear(2022);
        vehicle.setDailyRate(new BigDecimal("500.00"));
        vehicle.setStatus(VehicleStatus.DISPONIBLE);
        vehicle.setCategory(category);

        employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeNumber("EMP001");
        employee.setFullName("Empleado Prueba");
    }

    private void mockFind() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee));
    }

    @Test
    void crearRentaCambiaVehiculoARentado() {
        mockFind();
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 1L, start, start.plusDays(3), "ok");

        RentalResponse response = service.create(request, "EMP001");

        assertEquals("ACTIVA", response.status());
        assertEquals(new BigDecimal("1500.00"), response.estimatedTotal());
        assertEquals(VehicleStatus.RENTADO, vehicle.getStatus());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void noSePuedeRentarVehiculoEnMantenimiento() {
        vehicle.setStatus(VehicleStatus.MANTENIMIENTO);
        mockFind();

        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 1L, start, start.plusDays(2), null);

        assertThrows(BusinessException.class, () -> service.create(request, "EMP001"));
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void noSePuedeRentarVehiculoYaRentado() {
        vehicle.setStatus(VehicleStatus.RENTADO);
        mockFind();

        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 1L, start, start.plusDays(2), null);

        assertThrows(BusinessException.class, () -> service.create(request, "EMP001"));
    }

    @Test
    void fechaFinAntesDeInicioMarcaError() {
        mockFind();
        LocalDate start = LocalDate.now().plusDays(5);
        RentalRequest request = new RentalRequest(1L, 1L, start, start.minusDays(1), null);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(request, "EMP001"));
        assertTrue(ex.getMessage().contains("fecha de fin"));
    }

    @Test
    void rentaMayorAlMaximoDeDias() {
        mockFind();
        LocalDate start = LocalDate.now();
        RentalRequest request = new RentalRequest(1L, 1L, start, start.plusDays(40), null);

        assertThrows(BusinessException.class, () -> service.create(request, "EMP001"));
    }

    @Test
    void devolucionLiberaElVehiculo() {
        Rental rental = activeRental();
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        ReturnRequest request = new ReturnRequest(rental.getStartDate().plusDays(2),
                VehicleStatus.DISPONIBLE, "Sin detalles", "Todo bien");

        RentalResponse response = service.registerReturn(10L, request);

        assertEquals("FINALIZADA", response.status());
        assertEquals(new BigDecimal("1000.00"), response.finalTotal());
        assertEquals(VehicleStatus.DISPONIBLE, vehicle.getStatus());
    }

    @Test
    void devolucionConFallaMandaAMantenimiento() {
        Rental rental = activeRental();
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        ReturnRequest request = new ReturnRequest(null, VehicleStatus.MANTENIMIENTO, "Falla en motor", null);
        service.registerReturn(10L, request);

        assertEquals(VehicleStatus.MANTENIMIENTO, vehicle.getStatus());
        assertEquals("Falla en motor", vehicle.getConditionNotes());
    }

    @Test
    void noSePuedeDevolverRentaFinalizada() {
        Rental rental = activeRental();
        rental.setStatus(RentalStatus.FINALIZADA);
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));

        ReturnRequest request = new ReturnRequest(null, VehicleStatus.DISPONIBLE, null, null);

        assertThrows(BusinessException.class, () -> service.registerReturn(10L, request));
    }

    private Rental activeRental() {
        vehicle.setStatus(VehicleStatus.RENTADO);
        Rental rental = new Rental();
        rental.setId(10L);
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(LocalDate.now().minusDays(1));
        rental.setEndDate(LocalDate.now().plusDays(3));
        rental.setDailyRate(new BigDecimal("500.00"));
        rental.setEstimatedTotal(new BigDecimal("2000.00"));
        rental.setStatus(RentalStatus.ACTIVA);
        return rental;
    }
}
