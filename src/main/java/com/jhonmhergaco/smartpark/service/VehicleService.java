package com.jhonmhergaco.smartpark.service;

import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.VehicleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle registerVehicle(Vehicle vehicle) {
        if (vehicleRepository.existsById(vehicle.getLicensePlate())) {
            throw new BusinessException("Vehicle already exists");
        }

        return vehicleRepository.save(vehicle);
    }
}
