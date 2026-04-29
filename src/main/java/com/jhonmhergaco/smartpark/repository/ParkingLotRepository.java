package com.jhonmhergaco.smartpark.repository;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, String> {
}
