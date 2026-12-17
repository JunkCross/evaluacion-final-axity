package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.AvailabilityReport;
import com.axity.rentavehiculos.dto.RentalReport;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.entity.Rental;
import com.axity.rentavehiculos.entity.RentalStatus;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.mapper.EntityMapper;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportService(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Rentas realizadas en un rango de fechas (por fecha de inicio).
     */
    @Transactional(readOnly = true)
    public RentalReport rentalsByPeriod(LocalDate from, LocalDate to) {
        if (from == null) {
            from = LocalDate.now().withDayOfMonth(1);
        }
        if (to == null) {
            to = LocalDate.now();
        }
        if (to.isBefore(from)) {
            throw new BusinessException("La fecha final debe ser mayor o igual a la inicial");
        }
        List<Rental> rentals = rentalRepository.findByStartDateBetweenOrderByStartDate(from, to);
        return buildReport(from, to, rentals);
    }

    @Transactional(readOnly = true)
    public RentalReport activeRentals() {
        List<Rental> rentals = rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVA);
        return buildReport(null, null, rentals);
    }

    @Transactional(readOnly = true)
    public AvailabilityReport availability() {
        long total = vehicleRepository.count();
        long available = vehicleRepository.countByStatus(VehicleStatus.DISPONIBLE);
        long rented = vehicleRepository.countByStatus(VehicleStatus.RENTADO);
        long maintenance = vehicleRepository.countByStatus(VehicleStatus.MANTENIMIENTO);
        List<VehicleResponse> list = vehicleRepository.findByStatusOrderByBrand(VehicleStatus.DISPONIBLE)
                .stream().map(EntityMapper::toResponse).toList();
        return new AvailabilityReport(total, available, rented, maintenance, list);
    }

    private RentalReport buildReport(LocalDate from, LocalDate to, List<Rental> rentals) {
        BigDecimal total = BigDecimal.ZERO;
        for (Rental r : rentals) {
            // si ya se devolvio se toma el total final, si no el estimado
            BigDecimal amount = r.getFinalTotal() != null ? r.getFinalTotal() : r.getEstimatedTotal();
            total = total.add(amount);
        }
        List<RentalResponse> list = rentals.stream().map(EntityMapper::toResponse).toList();
        return new RentalReport(from, to, list.size(), total, list);
    }
}
