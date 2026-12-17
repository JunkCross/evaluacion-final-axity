package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.CustomerRequest;
import com.axity.rentavehiculos.dto.CustomerResponse;
import com.axity.rentavehiculos.entity.Customer;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RentalRepository rentalRepository;

    private CustomerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CustomerServiceImpl(customerRepository, rentalRepository, 18);
    }

    @Test
    void crearClienteMayorDeEdad() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(5L);
            return c;
        });
        CustomerRequest request = new CustomerRequest("  Ana Lopez ", "Calle 1", LocalDate.of(1995, 5, 5), "5512345678");

        CustomerResponse response = service.create(request);

        assertEquals(5L, response.id());
        assertEquals("Ana Lopez", response.fullName());
    }

    @Test
    void clienteMenorDeEdadNoSePuedeRegistrar() {
        CustomerRequest request = new CustomerRequest("Nino", "Calle 1", LocalDate.now().minusYears(16), "5512345678");

        assertThrows(BusinessException.class, () -> service.create(request));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void buscarClienteQueNoExiste() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void noSeEliminaClienteConRentas() {
        Customer c = new Customer();
        c.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));
        when(rentalRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.delete(1L));
        verify(customerRepository, never()).delete(any());
    }
}
