package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.LoginRequest;
import com.axity.rentavehiculos.dto.LoginResponse;
import com.axity.rentavehiculos.entity.Employee;
import com.axity.rentavehiculos.exception.InvalidCredentialsException;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByEmployeeNumber(request.employeeNumber().trim().toUpperCase())
                .orElseThrow(() -> new InvalidCredentialsException("Usuario o contraseña incorrectos"));

        if (!employee.isActive() || !passwordEncoder.matches(request.password(), employee.getPassword())) {
            throw new InvalidCredentialsException("Usuario o contraseña incorrectos");
        }

        String token = jwtService.generateToken(employee.getEmployeeNumber(), employee.getRole());
        return new LoginResponse(token, employee.getEmployeeNumber(), employee.getFullName());
    }
}
