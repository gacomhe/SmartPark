package com.jhonmhergaco.smartpark.service;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ParkingLotService {
    private final ParkingLotRepository parkingLotRepository;

    public ParkingLotService(ParkingLotRepository parkingLotRepository) {
        this.parkingLotRepository = parkingLotRepository;
    }

    public ParkingLot registerParkingLot(ParkingLot parkingLot) {
        if (parkingLotRepository.existsById(parkingLot.getLotId())) {
            throw new BusinessException("Parking lot already exists");
        }

        parkingLot.setOccupiedSpaces(0); // enforce default

        return parkingLotRepository.save(parkingLot);
    }

    public Map<String, Object> getLotStatus(String lotId) {

        ParkingLot lot = parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new BusinessException("Lot not found"));

        Map<String, Object> map = new HashMap<>();
        map.put("capacity", lot.getCapacity());
        map.put("occupied", lot.getOccupiedSpaces());
        map.put("available", lot.getCapacity() - lot.getOccupiedSpaces());

        return map;
    }
}
