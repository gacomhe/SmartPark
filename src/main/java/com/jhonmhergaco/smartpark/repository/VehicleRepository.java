package com.jhonmhergaco.smartpark.repository;

import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {
}
