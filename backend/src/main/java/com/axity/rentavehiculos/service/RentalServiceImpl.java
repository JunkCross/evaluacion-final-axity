package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;
import com.axity.rentavehiculos.entity.*;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.EntityMapper;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.EmployeeRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final RentalCostCalculator costCalculator;
    private final int maxRentalDays;

    public RentalServiceImpl(RentalRepository rentalRepository, VehicleRepository vehicleRepository,
                             CustomerRepository customerRepository, EmployeeRepository employeeRepository,
                             RentalCostCalculator costCalculator,
                             @Value("${app.business.max-rental-days:30}") int maxRentalDays) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.costCalculator = costCalculator;
        this.maxRentalDays = maxRentalDays;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalResponse> findAll(String status) {
        List<Rental> rentals;
        if (status == null || status.isBlank()) {
            rentals = rentalRepository.findAllByOrderByIdDesc();
        } else {
            RentalStatus rentalStatus = parseStatus(status);
            rentals = rentalRepository.findByStatusOrderByStartDateDesc(rentalStatus);
        }
        return rentals.stream().map(EntityMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        return EntityMapper.toResponse(getRental(id));
    }

    @Override
    @Transactional
    public RentalResponse create(RentalRequest request, String employeeNumber) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado"));
        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado"));

        validateDates(request.startDate(), request.endDate());

        // regla principal: solo se rentan vehiculos disponibles
        if (!vehicle.isAvailable()) {
            throw new BusinessException("El vehiculo " + vehicle.getPlate()
                    + " no esta disponible (estado actual: " + vehicle.getStatus() + ")");
        }

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(request.startDate());
        rental.setEndDate(request.endDate());
        rental.setDailyRate(vehicle.getDailyRate());
        rental.setEstimatedTotal(costCalculator.calculateTotal(request.startDate(), request.endDate(),
                vehicle.getDailyRate()));
        rental.setStatus(RentalStatus.ACTIVA);
        rental.setStartNotes(request.startNotes());

        vehicle.setStatus(VehicleStatus.RENTADO);
        vehicleRepository.save(vehicle);

        return EntityMapper.toResponse(rentalRepository.save(rental));
    }

    @Override
    @Transactional
    public RentalResponse registerReturn(Long id, ReturnRequest request) {
        Rental rental = getRental(id);

        if (rental.getStatus() != RentalStatus.ACTIVA) {
            throw new BusinessException("La renta ya fue finalizada");
        }
        if (request.vehicleStatus() == VehicleStatus.RENTADO) {
            throw new BusinessException("Al devolver, el vehiculo debe quedar DISPONIBLE o en MANTENIMIENTO");
        }

        LocalDate returnDate = request.returnDate() != null ? request.returnDate() : LocalDate.now();
        if (returnDate.isBefore(rental.getStartDate())) {
            throw new BusinessException("La fecha de devolucion no puede ser antes del inicio de la renta");
        }

        rental.setReturnDate(returnDate);
        rental.setFinalTotal(costCalculator.calculateTotal(rental.getStartDate(), returnDate, rental.getDailyRate()));
        rental.setReturnNotes(request.returnNotes());
        rental.setStatus(RentalStatus.FINALIZADA);

        // se libera el vehiculo (o se manda a mantenimiento si viene con falla)
        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(request.vehicleStatus());
        if (request.conditionNotes() != null && !request.conditionNotes().isBlank()) {
            vehicle.setConditionNotes(request.conditionNotes());
        }
        vehicleRepository.save(vehicle);

        return EntityMapper.toResponse(rentalRepository.save(rental));
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start.isBefore(LocalDate.now())) {
            throw new BusinessException("La fecha de inicio no puede ser anterior a hoy");
        }
        if (end.isBefore(start)) {
            throw new BusinessException("La fecha de fin debe ser igual o posterior a la de inicio");
        }
        if (costCalculator.calculateDays(start, end) > maxRentalDays) {
            throw new BusinessException("La renta no puede ser mayor a " + maxRentalDays + " dias");
        }
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada con id " + id));
    }

    private RentalStatus parseStatus(String status) {
        try {
            return RentalStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Estado de renta invalido: " + status);
        }
    }
}
