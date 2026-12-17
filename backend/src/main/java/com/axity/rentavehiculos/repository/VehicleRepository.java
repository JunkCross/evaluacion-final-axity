package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByStatusOrderByBrand(VehicleStatus status);

    List<Vehicle> findAllByOrderByIdAsc();

    long countByStatus(VehicleStatus status);

    boolean existsByPlateIgnoreCase(String plate);

    boolean existsByPlateIgnoreCaseAndIdNot(String plate, Long id);
}
