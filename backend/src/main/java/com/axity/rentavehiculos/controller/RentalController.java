package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<RentalResponse> findAll(@RequestParam(required = false) String status) {
        return rentalService.findAll(status);
    }

    @GetMapping("/{id}")
    public RentalResponse findById(@PathVariable Long id) {
        return rentalService.findById(id);
    }

    @PostMapping
    public ResponseEntity<RentalResponse> create(@Valid @RequestBody RentalRequest request,
                                                 Authentication authentication) {
        // el empleado que registra la renta es el que viene en el token
        RentalResponse response = rentalService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}/return")
    public RentalResponse registerReturn(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return rentalService.registerReturn(id, request);
    }
}
