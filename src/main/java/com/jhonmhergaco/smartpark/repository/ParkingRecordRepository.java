package com.jhonmhergaco.smartpark.repository;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.entity.ParkingRecord;
import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.enums.ParkingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Integer> {
    Optional<ParkingRecord> findByVehicleAndStatus(Vehicle vehicle, ParkingStatus status);

    List<ParkingRecord> findByParkingLotAndStatus(ParkingLot lot, ParkingStatus status);

    List<ParkingRecord> findByStatusAndCheckInTimeBefore(ParkingStatus status, LocalDateTime time);

    long countByParkingLotAndStatus(ParkingLot parkingLot, ParkingStatus status);
}
