package com.axity.rentavehiculos.controller;

import com.axity.rentavehiculos.dto.AvailabilityReport;
import com.axity.rentavehiculos.dto.RentalReport;
import com.axity.rentavehiculos.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/rentals")
    public RentalReport rentals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.rentalsByPeriod(from, to);
    }

    @GetMapping("/active-rentals")
    public RentalReport activeRentals() {
        return reportService.activeRentals();
    }

    @GetMapping("/availability")
    public AvailabilityReport availability() {
        return reportService.availability();
    }
}
