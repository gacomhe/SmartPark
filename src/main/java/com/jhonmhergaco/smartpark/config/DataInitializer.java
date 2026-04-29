package com.jhonmhergaco.smartpark.config;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.entity.ParkingRecord;
import com.jhonmhergaco.smartpark.entity.User;
import com.jhonmhergaco.smartpark.entity.Vehicle;
import com.jhonmhergaco.smartpark.enums.ParkingStatus;
import com.jhonmhergaco.smartpark.enums.VehicleType;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import com.jhonmhergaco.smartpark.repository.ParkingRecordRepository;
import com.jhonmhergaco.smartpark.repository.UserRepository;
import com.jhonmhergaco.smartpark.repository.VehicleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository,
                                PasswordEncoder passwordEncoder,
                                ParkingLotRepository parkingLotRepository,
                                VehicleRepository vehicleRepository,
                                ParkingRecordRepository parkingRecordRepository) {
        return args -> {
            // =====================
            // USER
            // =====================
            userRepository.save(new User("admin",
                    passwordEncoder.encode("1234"),
                    "ADMIN"));

            // =====================
            // LOTS
            // =====================
            ParkingLot lot1 = new ParkingLot("LOT-1", "Manila", 10, 0, 2.5);
            ParkingLot lot2 = new ParkingLot("LOT-2", "Quezon City", 5, 0, 3.0);
            ParkingLot lot3 = new ParkingLot("LOT-3", "Makati", 3, 0, 4.0);

            parkingLotRepository.saveAll(List.of(lot1, lot2, lot3));

            // =====================
            // VEHICLES (LOT 1 - FULL 10)
            // =====================
            Vehicle v1 = new Vehicle("ABC-001", VehicleType.CAR, "Driver 1");
            Vehicle v2 = new Vehicle("ABC-002", VehicleType.MOTORCYCLE, "Driver 2");
            Vehicle v3 = new Vehicle("ABC-003", VehicleType.TRUCK, "Driver 3");
            Vehicle v4 = new Vehicle("ABC-004", VehicleType.CAR, "Driver 4");
            Vehicle v5 = new Vehicle("ABC-005", VehicleType.CAR, "Driver 5");
            Vehicle v6 = new Vehicle("ABC-006", VehicleType.MOTORCYCLE, "Driver 6");
            Vehicle v7 = new Vehicle("ABC-007", VehicleType.TRUCK, "Driver 7");
            Vehicle v8 = new Vehicle("ABC-008", VehicleType.CAR, "Driver 8");
            Vehicle v9 = new Vehicle("ABC-009", VehicleType.CAR, "Driver 9");
            Vehicle v10 = new Vehicle("ABC-010", VehicleType.MOTORCYCLE, "Driver 10");

            // LOT 2 (FULL 5)
            Vehicle v11 = new Vehicle("XYZ-001", VehicleType.CAR, "Driver 11");
            Vehicle v12 = new Vehicle("XYZ-002", VehicleType.MOTORCYCLE, "Driver 12");
            Vehicle v13 = new Vehicle("XYZ-003", VehicleType.TRUCK, "Driver 13");
            Vehicle v14 = new Vehicle("XYZ-004", VehicleType.CAR, "Driver 14");
            Vehicle v15 = new Vehicle("XYZ-005", VehicleType.MOTORCYCLE, "Driver 15");

            // LOT 3 (3 valid + 2 overflow)
            Vehicle v16 = new Vehicle("MKT-001", VehicleType.CAR, "Driver 16");
            Vehicle v17 = new Vehicle("MKT-002", VehicleType.MOTORCYCLE, "Driver 17");
            Vehicle v18 = new Vehicle("MKT-003", VehicleType.TRUCK, "Driver 18");
            Vehicle v19 = new Vehicle("MKT-004", VehicleType.CAR, "Driver 19");
            Vehicle v20 = new Vehicle("MKT-005", VehicleType.MOTORCYCLE, "Driver 20");

            vehicleRepository.saveAll(List.of(
                    v1, v2, v3, v4, v5, v6, v7, v8, v9, v10,
                    v11, v12, v13, v14, v15,
                    v16, v17, v18, v19, v20
            ));

            // =====================
            // PARKING RECORDS
            // =====================
            List<ParkingRecord> records = List.of(

                    // LOT 1 - FULL
                    new ParkingRecord(v1, lot1, LocalDateTime.now().minusMinutes(5), null, ParkingStatus.PARKED),
                    new ParkingRecord(v2, lot1, LocalDateTime.now().minusMinutes(10), null, ParkingStatus.PARKED),
                    new ParkingRecord(v3, lot1, LocalDateTime.now().minusMinutes(15), null, ParkingStatus.PARKED),
                    new ParkingRecord(v4, lot1, LocalDateTime.now().minusMinutes(20), null, ParkingStatus.PARKED),
                    new ParkingRecord(v5, lot1, LocalDateTime.now().minusMinutes(25), null, ParkingStatus.PARKED),
                    new ParkingRecord(v6, lot1, LocalDateTime.now().minusMinutes(30), null, ParkingStatus.PARKED),
                    new ParkingRecord(v7, lot1, LocalDateTime.now().minusMinutes(35), null, ParkingStatus.PARKED),
                    new ParkingRecord(v8, lot1, LocalDateTime.now().minusMinutes(40), null, ParkingStatus.PARKED),
                    new ParkingRecord(v9, lot1, LocalDateTime.now().minusMinutes(45), null, ParkingStatus.PARKED),
                    new ParkingRecord(v10, lot1, LocalDateTime.now().minusMinutes(50), null, ParkingStatus.PARKED),

                    // LOT 2 - FULL
                    new ParkingRecord(v11, lot2, LocalDateTime.now().minusMinutes(60), null, ParkingStatus.PARKED),
                    new ParkingRecord(v12, lot2, LocalDateTime.now().minusMinutes(70), null, ParkingStatus.PARKED),
                    new ParkingRecord(v13, lot2, LocalDateTime.now().minusMinutes(80), null, ParkingStatus.PARKED),
                    new ParkingRecord(v14, lot2, LocalDateTime.now().minusMinutes(90), null, ParkingStatus.PARKED),
                    new ParkingRecord(v15, lot2, LocalDateTime.now().minusMinutes(100), null, ParkingStatus.PARKED),

                    // LOT 3 - EDGE CASE (3 allowed + 2 rejected)
                    new ParkingRecord(v16, lot3, LocalDateTime.now().minusMinutes(10), null, ParkingStatus.PARKED),
                    new ParkingRecord(v17, lot3, LocalDateTime.now().minusMinutes(20), null, ParkingStatus.PARKED),
                    new ParkingRecord(v18, lot3, LocalDateTime.now().minusMinutes(30), null, ParkingStatus.PARKED),
                    new ParkingRecord(v19, lot3, LocalDateTime.now().minusMinutes(40), null, ParkingStatus.REJECTED),
                    new ParkingRecord(v20, lot3, LocalDateTime.now().minusMinutes(50), null, ParkingStatus.REJECTED)
            );

            parkingRecordRepository.saveAll(records);

            lot1.setOccupiedSpaces(
                    (int) parkingRecordRepository.countByParkingLotAndStatus(lot1, ParkingStatus.PARKED)
            );

            lot2.setOccupiedSpaces(
                    (int) parkingRecordRepository.countByParkingLotAndStatus(lot2, ParkingStatus.PARKED)
            );

            lot3.setOccupiedSpaces(
                    (int) parkingRecordRepository.countByParkingLotAndStatus(lot3, ParkingStatus.PARKED)
            );

            parkingLotRepository.saveAll(List.of(lot1, lot2, lot3));

            System.out.println("✅ Initial data loaded successfully!");
        };
    }
}