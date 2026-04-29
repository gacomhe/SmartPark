package com.jhonmhergaco.smartpark.service;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.entity.ParkingRecord;
import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.enums.ParkingStatus;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import com.jhonmhergaco.smartpark.repository.ParkingRecordRepository;
import com.jhonmhergaco.smartpark.repository.VehicleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ParkingRecordService {

    private final ParkingLotRepository parkingLotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingRecordRepository parkingRecordRepository;

    public ParkingRecordService(ParkingLotRepository parkingLotRepository,
                          VehicleRepository vehicleRepository,
                          ParkingRecordRepository parkingRecordRepository) {
        this.parkingLotRepository = parkingLotRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingRecordRepository = parkingRecordRepository;
    }

    @Transactional
    public Map<String, Object> checkIn(String lotId, String plate) {

        ParkingLot lot = parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new BusinessException("Lot not found"));

        Vehicle vehicle = vehicleRepository.findById(plate)
                .orElseThrow(() -> new BusinessException("Vehicle not found"));

        if (lot.isFull()) {
            throw new BusinessException("Parking lot is full");
        }

        parkingRecordRepository.findByVehicleAndStatus(vehicle, ParkingStatus.PARKED)
                .ifPresent(r -> { throw new BusinessException("Vehicle already parked"); });

        ParkingRecord record = new ParkingRecord();
        record.setVehicle(vehicle);
        record.setParkingLot(lot);
        record.setCheckInTime(LocalDateTime.now());
        record.setStatus(ParkingStatus.PARKED);

        parkingRecordRepository.save(record);

        lot.setOccupiedSpaces(lot.getOccupiedSpaces() + 1);
        parkingLotRepository.save(lot);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Checked in successfully");
        response.put("Lot Id ", lotId);
        response.put("Plate", plate);

        return response;
    }

    @Transactional
    public Map<String, Object> checkOut(String plate) {

        Vehicle vehicle = vehicleRepository.findById(plate)
                .orElseThrow(() -> new BusinessException("Vehicle not found"));

        ParkingRecord record = parkingRecordRepository
                .findByVehicleAndStatus(vehicle, ParkingStatus.PARKED)
                .orElseThrow(() -> new BusinessException("Vehicle not parked"));

        record.setCheckOutTime(LocalDateTime.now());
        record.setStatus(ParkingStatus.CHECKED_OUT);

        long minutes = Math.max(1,
                Duration.between(record.getCheckInTime(), record.getCheckOutTime()).toMinutes()
        );

        double cost = minutes * record.getParkingLot().getCostPerMinute();

        ParkingLot lot = record.getParkingLot();
        lot.setOccupiedSpaces(lot.getOccupiedSpaces() - 1);

        parkingRecordRepository.save(record);
        parkingLotRepository.save(lot);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Total Cost: " + cost);
        response.put("Lot Id", lot.getLotId());
        response.put("Plate", plate);

        return response;
    }

    public List<Vehicle> getVehiclesInLot(String lotId) {

        ParkingLot lot = parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new BusinessException("Lot not found"));

        return parkingRecordRepository.findByParkingLotAndStatus(lot, ParkingStatus.PARKED)
                .stream()
                .map(ParkingRecord::getVehicle)
                .toList();
    }
}
