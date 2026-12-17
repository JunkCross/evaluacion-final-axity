package com.axity.rentavehiculos.mapper;

import com.axity.rentavehiculos.dto.*;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.Customer;
import com.axity.rentavehiculos.entity.Rental;
import com.axity.rentavehiculos.entity.Vehicle;

import java.time.LocalDate;
import java.time.Period;

/**
 * Clase con metodos estaticos para convertir entidades a DTOs.
 * Asi no exponemos las entidades directamente en los controllers.
 */
public final class EntityMapper {

    private EntityMapper() {
    }

    public static CustomerResponse toResponse(Customer c) {
        int age = Period.between(c.getBirthDate(), LocalDate.now()).getYears();
        return new CustomerResponse(c.getId(), c.getFullName(), c.getAddress(),
                c.getBirthDate(), c.getPhone(), age);
    }

    public static CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), c.getDailyRate());
    }

    public static VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(v.getId(), v.getPlate(), v.getBrand(), v.getModel(), v.getYear(),
                v.getColor(), v.getSeats(), v.getTransmission(), v.getDailyRate(),
                v.getStatus().name(), v.getConditionNotes(),
                v.getCategory().getId(), v.getCategory().getName());
    }

    public static RentalResponse toResponse(Rental r) {
        Vehicle v = r.getVehicle();
        String description = v.getBrand() + " " + v.getModel() + " " + v.getYear();
        return new RentalResponse(r.getId(), r.getCustomer().getId(), r.getCustomer().getFullName(),
                v.getId(), description, v.getPlate(), r.getEmployee().getFullName(),
                r.getStartDate(), r.getEndDate(), r.getReturnDate(), r.getDailyRate(),
                r.getEstimatedTotal(), r.getFinalTotal(), r.getStatus().name(),
                r.getStartNotes(), r.getReturnNotes());
    }
}
