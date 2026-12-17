package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.Rental;
import com.axity.rentavehiculos.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByStatusOrderByStartDateDesc(RentalStatus status);

    List<Rental> findAllByOrderByIdDesc();

    List<Rental> findByStartDateBetweenOrderByStartDate(LocalDate from, LocalDate to);

    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByCustomerId(Long customerId);
}
