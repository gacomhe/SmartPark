package com.jhonmhergaco.smartpark;

import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.exception.BusinessException;
import com.jhonmhergaco.smartpark.repository.VehicleRepository;
import com.jhonmhergaco.smartpark.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void registerVehicle_shouldSaveVehicle_whenNotExists() {

        // given
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");

        Mockito.when(vehicleRepository.existsById("ABC123"))
                .thenReturn(false);

        Mockito.when(vehicleRepository.save(vehicle))
                .thenReturn(vehicle);

        // when
        Vehicle result = vehicleService.registerVehicle(vehicle);

        // then
        assertEquals("ABC123", result.getLicensePlate());

        Mockito.verify(vehicleRepository).save(vehicle);
    }

    @Test
    void registerVehicle_shouldThrowException_whenVehicleAlreadyExists() {

        // given
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("ABC123");

        Mockito.when(vehicleRepository.existsById("ABC123"))
                .thenReturn(true);

        // when + then
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> vehicleService.registerVehicle(vehicle)
        );

        assertEquals("Vehicle already exists", ex.getMessage());

        Mockito.verify(vehicleRepository, Mockito.never())
                .save(Mockito.any());
    }
}
