package com.jhonmhergaco.smartpark;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import com.jhonmhergaco.smartpark.service.ParkingLotService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ParkingLotServiceTest {

    @Mock
    private ParkingLotRepository parkingLotRepository;

    @InjectMocks
    private ParkingLotService parkingLotService;

    // ----------------------------
    // registerParkingLot tests
    // ----------------------------

    @Test
    void registerParkingLot_shouldSaveLot_whenNotExists() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setCapacity(50);

        Mockito.when(parkingLotRepository.existsById("LOT-1"))
                .thenReturn(false);

        Mockito.when(parkingLotRepository.save(Mockito.any(ParkingLot.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        ParkingLot result = parkingLotService.registerParkingLot(lot);

        // then
        assertEquals(0, result.getOccupiedSpaces());
        assertEquals("LOT-1", result.getLotId());
        assertEquals(50, result.getCapacity());

        Mockito.verify(parkingLotRepository).save(lot);
    }

    @Test
    void registerParkingLot_shouldThrowException_whenLotAlreadyExists() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");

        Mockito.when(parkingLotRepository.existsById("LOT-1"))
                .thenReturn(true);

        // when + then
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingLotService.registerParkingLot(lot)
        );

        assertEquals("Parking lot already exists", ex.getMessage());

        Mockito.verify(parkingLotRepository, Mockito.never()).save(Mockito.any());
    }

    // ----------------------------
    // getLotStatus tests
    // ----------------------------

    @Test
    void getLotStatus_shouldReturnCorrectStatus_whenLotExists() {

        // given
        ParkingLot lot = new ParkingLot();
        lot.setLotId("LOT-1");
        lot.setCapacity(100);
        lot.setOccupiedSpaces(30);

        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.of(lot));

        // when
        Map<String, Object> result = parkingLotService.getLotStatus("LOT-1");

        // then
        assertEquals(100, result.get("capacity"));
        assertEquals(30, result.get("occupied"));
        assertEquals(70, result.get("available"));
    }

    @Test
    void getLotStatus_shouldThrowException_whenLotNotFound() {

        // given
        Mockito.when(parkingLotRepository.findById("LOT-1"))
                .thenReturn(Optional.empty());

        // when + then
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> parkingLotService.getLotStatus("LOT-1")
        );

        assertEquals("Lot not found", ex.getMessage());
    }
}
