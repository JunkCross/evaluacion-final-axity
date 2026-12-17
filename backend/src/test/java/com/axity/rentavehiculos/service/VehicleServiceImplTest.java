package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.dto.VehicleStatusRequest;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.repository.CategoryRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private VehicleServiceImpl service;

    private Category category() {
        Category c = new Category();
        c.setId(1L);
        c.setName("SUV");
        c.setDailyRate(new BigDecimal("1200.00"));
        return c;
    }

    @Test
    void crearVehiculoSinTarifaUsaLaDeLaCategoria() {
        when(vehicleRepository.existsByPlateIgnoreCase("AAA-111")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        VehicleRequest request = new VehicleRequest("aaa-111", "Mazda", "CX-5", 2024, "Azul", 5,
                "automatica", null, 1L, null);

        VehicleResponse response = service.create(request);

        assertEquals("AAA-111", response.plate());
        assertEquals(new BigDecimal("1200.00"), response.dailyRate());
        assertEquals("DISPONIBLE", response.status());
    }

    @Test
    void placaDuplicada() {
        when(vehicleRepository.existsByPlateIgnoreCase("AAA-111")).thenReturn(true);
        VehicleRequest request = new VehicleRequest("AAA-111", "Mazda", "CX-5", 2024, "Azul", 5,
                "AUTOMATICA", null, 1L, null);

        assertThrows(BusinessException.class, () -> service.create(request));
    }

    @Test
    void noSeCambiaEstadoDeVehiculoRentado() {
        Vehicle v = new Vehicle();
        v.setId(3L);
        v.setStatus(VehicleStatus.RENTADO);
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(v));

        VehicleStatusRequest request = new VehicleStatusRequest(VehicleStatus.DISPONIBLE, null);

        assertThrows(BusinessException.class, () -> service.changeStatus(3L, request));
    }
}
