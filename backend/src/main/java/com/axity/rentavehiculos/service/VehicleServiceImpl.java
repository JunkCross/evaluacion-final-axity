package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.VehicleRequest;
import com.axity.rentavehiculos.dto.VehicleResponse;
import com.axity.rentavehiculos.dto.VehicleStatusRequest;
import com.axity.rentavehiculos.entity.Category;
import com.axity.rentavehiculos.entity.RentalStatus;
import com.axity.rentavehiculos.entity.Vehicle;
import com.axity.rentavehiculos.entity.VehicleStatus;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.EntityMapper;
import com.axity.rentavehiculos.repository.CategoryRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, CategoryRepository categoryRepository,
                              RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
        this.rentalRepository = rentalRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll() {
        return vehicleRepository.findAllByOrderByIdAsc().stream().map(EntityMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAvailable() {
        return vehicleRepository.findByStatusOrderByBrand(VehicleStatus.DISPONIBLE).stream()
                .map(EntityMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return EntityMapper.toResponse(getVehicle(id));
    }

    @Override
    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        String plate = request.plate().trim().toUpperCase();
        if (vehicleRepository.existsByPlateIgnoreCase(plate)) {
            throw new BusinessException("Ya existe un vehiculo con la placa " + plate);
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setStatus(VehicleStatus.DISPONIBLE);
        fill(vehicle, request);
        return EntityMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = getVehicle(id);
        String plate = request.plate().trim().toUpperCase();
        if (vehicleRepository.existsByPlateIgnoreCaseAndIdNot(plate, id)) {
            throw new BusinessException("Ya existe otro vehiculo con la placa " + plate);
        }
        fill(vehicle, request);
        return EntityMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponse changeStatus(Long id, VehicleStatusRequest request) {
        Vehicle vehicle = getVehicle(id);

        // el estado RENTADO solo lo pone el proceso de renta
        if (request.status() == VehicleStatus.RENTADO) {
            throw new BusinessException("El estado RENTADO solo se asigna al registrar una renta");
        }
        if (vehicle.getStatus() == VehicleStatus.RENTADO) {
            throw new BusinessException("El vehiculo esta rentado, primero registre la devolucion");
        }

        vehicle.setStatus(request.status());
        if (request.conditionNotes() != null) {
            vehicle.setConditionNotes(request.conditionNotes());
        }
        return EntityMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getVehicle(id);
        if (rentalRepository.existsByVehicleIdAndStatus(id, RentalStatus.ACTIVA)) {
            throw new BusinessException("No se puede eliminar un vehiculo con una renta activa");
        }
        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessException("No se puede eliminar el vehiculo porque tiene historial de rentas");
        }
        vehicleRepository.delete(vehicle);
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado con id " + id));
    }

    private void fill(Vehicle vehicle, VehicleRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada"));

        vehicle.setPlate(request.plate().trim().toUpperCase());
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setYear(request.year());
        vehicle.setColor(request.color());
        vehicle.setSeats(request.seats());
        vehicle.setTransmission(request.transmission().toUpperCase());
        vehicle.setCategory(category);
        vehicle.setConditionNotes(request.conditionNotes());
        // si no mandan tarifa se toma la de la categoria
        vehicle.setDailyRate(request.dailyRate() != null ? request.dailyRate() : category.getDailyRate());
    }
}
