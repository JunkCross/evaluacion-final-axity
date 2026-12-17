package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.LoginRequest;
import com.axity.rentavehiculos.dto.LoginResponse;
import com.axity.rentavehiculos.entity.Employee;
import com.axity.rentavehiculos.exception.InvalidCredentialsException;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.security.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService(
            "c2lzdGVtYS1yZW50YS12ZWhpY3Vsb3MtYXhpdHktY2xhdmUtc2VjcmV0YS0yMDI2", 60000);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(employeeRepository, encoder, jwtService);
    }

    private Employee employee() {
        Employee e = new Employee();
        e.setEmployeeNumber("EMP001");
        e.setFullName("Empleado Prueba");
        e.setPassword(encoder.encode("emp123"));
        e.setRole("EMPLOYEE");
        e.setActive(true);
        return e;
    }

    @Test
    void loginCorrectoRegresaTokenValido() {
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee()));

        LoginResponse response = authService.login(new LoginRequest("emp001", "emp123"));

        assertNotNull(response.token());
        Claims claims = jwtService.validateToken(response.token());
        assertNotNull(claims);
        assertEquals("EMP001", claims.getSubject());
        assertEquals("EMPLOYEE", claims.get("role", String.class));
    }

    @Test
    void passwordIncorrecto() {
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(employee()));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("EMP001", "otra")));
    }

    @Test
    void tokenFalsoNoEsValido() {
        assertNull(jwtService.validateToken("esto.no.esuntoken"));
    }
}
