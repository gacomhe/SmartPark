package com.jhonmhergaco.smartpark.controller;

import com.jhonmhergaco.smartpark.service.ParkingRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ParkingRecordController {

    private final ParkingRecordService service;

    public ParkingRecordController(ParkingRecordService service) {
        this.service = service;
    }

    @PostMapping("/check-in")
    public ResponseEntity<?> checkIn(@RequestParam String lotId,
                                     @RequestParam String plate) {
        return ResponseEntity.ok(service.checkIn(lotId, plate));
    }

    @PostMapping("/check-out")
    public ResponseEntity<?> checkOut(@RequestParam String plate) {
        return ResponseEntity.ok(service.checkOut(plate));
    }

    @GetMapping("/lots/{id}/vehicles")
    public ResponseEntity<?> vehicles(@PathVariable String id) {
        return ResponseEntity.ok(service.getVehiclesInLot(id));
    }
}
