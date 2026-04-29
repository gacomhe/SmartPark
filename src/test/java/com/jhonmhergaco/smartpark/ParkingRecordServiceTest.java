package com.jhonmhergaco.smartpark;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.entity.ParkingRecord;
import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.enums.ParkingStatus;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import com.jhonmhergaco.smartpark.repository.ParkingRecordRepository;
import com.jhonmhergaco.smartpark.repository.VehicleRepository;
import com.jhonmhergaco.smartpark.service.ParkingRecordService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ParkingRecordServiceTest {

    @Mock
    private ParkingLotRepository parkingLotRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingRecordRepository parkingRecordRepository;

    @InjectMocks
    private ParkingRecordService parkingRecordService;

    // ----------------------------
    // CHECK IN TESTS
    // ----------------------------

    @Test
    void checkIn_shouldSuccess_whenValidRequest() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setOccupiedSpaces(0);
        lot.setCapacity(10);

        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber("ABC123");

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.of(lot));

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.of(vehicle));

        Mockito.when(parkingRecordRepository.findByVehicleAndStatus(
                        Mockito.eq(vehicle),
                        Mockito.eq(ParkingStatus.PARKED)))
                .thenReturn(Optional.empty());

        Mockito.when(parkingRecordRepository.save(Mockito.any(ParkingRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // when
        Map<String, Object> result = parkingRecordService.checkIn("LOT-1", "ABC123");

        // then
        assertEquals("Checked in successfully", result.get("message"));
        assertEquals("LOT-1", result.get("Lot Id "));
        assertEquals("ABC123", result.get("Plate"));

        Mockito.verify(parkingLotRepository).save(lot);
        assertEquals(1, lot.getOccupiedSpaces());
    }

    @Test
    void checkIn_shouldThrow_whenLotNotFound() {

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingRecordService.checkIn("LOT-1", "ABC123")
        );

        assertEquals("Lot not found", ex.getMessage());
    }

    @Test
    void checkIn_shouldThrow_whenVehicleAlreadyParked() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setCapacity(10);
        lot.setOccupiedSpaces(5); // ❗ NOT FULL

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");

        ParkingRecord existingRecord = new ParkingRecord();

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.of(lot));

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.of(vehicle));

        Mockito.when(parkingRecordRepository.findByVehicleAndStatus(
                        Mockito.eq(vehicle),
                        Mockito.eq(ParkingStatus.PARKED)))
                .thenReturn(Optional.of(existingRecord));

        // when + then
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingRecordService.checkIn("LOT-1", "ABC123")
        );

        assertEquals("Vehicle already parked", ex.getMessage());
    }

    @Test
    void checkIn_shouldThrow_whenLotIsFull() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setCapacity(10);
        lot.setOccupiedSpaces(10); // FULL

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.of(lot));

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.of(vehicle));

        // IMPORTANT: do NOT stub parkingRecordRepository at all
        // because execution never reaches it

        // when + then
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingRecordService.checkIn("LOT-1", "ABC123")
        );

        assertEquals("Parking lot is full", ex.getMessage());
    }

    // ----------------------------
    // CHECK OUT TESTS
    // ----------------------------

    @Test
    void checkOut_shouldReturnCost_whenValid() {

        // given
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber("ABC123");

        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setCostPerMinute(5.0);
        lot.setOccupiedSpaces(1);

        ParkingRecord record = new ParkingRecord();
        record.setVehicle(vehicle);
        record.setParkingLot(lot);
        record.setCheckInTime(LocalDateTime.now().minusMinutes(10));
        record.setStatus(ParkingStatus.PARKED);

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.of(vehicle));

        Mockito.when(parkingRecordRepository.findByVehicleAndStatus(
                        vehicle, ParkingStatus.PARKED))
                .thenReturn(Optional.of(record));

        Mockito.when(parkingRecordRepository.save(Mockito.any()))
                .thenAnswer(inv -> inv.getArgument(0));

        // when
        Map<String, Object> result = parkingRecordService.checkOut("ABC123");

        // then
        assertTrue(result.get("message").toString().contains("Total Cost"));
        assertEquals("LOT-1", result.get("Lot Id"));
        assertEquals("ABC123", result.get("Plate"));

        assertEquals(ParkingStatus.CHECKED_OUT, record.getStatus());
        assertEquals(0, lot.getOccupiedSpaces());
    }

    @Test
    void checkOut_shouldThrow_whenVehicleNotFound() {

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingRecordService.checkOut("ABC123")
        );

        assertEquals("Vehicle not found", ex.getMessage());
    }

    @Test
    void checkOut_shouldThrow_whenVehicleNotParked() {

        Vehicle vehicle = new Vehicle();

        Mockito.when(vehicleRepository.findById("ABC123"))
                .thenReturn(Optional.of(vehicle));

        Mockito.when(parkingRecordRepository.findByVehicleAndStatus(
                        vehicle, ParkingStatus.PARKED))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingRecordService.checkOut("ABC123")
        );

        assertEquals("Vehicle not parked", ex.getMessage());
    }

    // ----------------------------
    // GET VEHICLES TEST
    // ----------------------------

    @Test
    void getVehiclesInLot_shouldReturnVehicles() {

        ParkingLot lot = new ParkingLot();

        Vehicle v1 = new Vehicle();
        Vehicle v2 = new Vehicle();

        ParkingRecord r1 = new ParkingRecord();
        r1.setVehicle(v1);

        ParkingRecord r2 = new ParkingRecord();
        r2.setVehicle(v2);

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.of(lot));

        Mockito.when(parkingRecordRepository.findByParkingLotAndStatus(
                        lot, ParkingStatus.PARKED))
                .thenReturn(List.of(r1, r2));

        List<Vehicle> result = parkingRecordService.getVehiclesInLot("LOT-1");

        assertEquals(2, result.size());
        assertTrue(result.contains(v1));
        assertTrue(result.contains(v2));
    }
}
