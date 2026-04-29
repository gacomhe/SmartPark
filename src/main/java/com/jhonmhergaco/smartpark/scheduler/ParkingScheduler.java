package com.jhonmhergaco.smartpark.scheduler;

import com.jhonmhergaco.smartpark.entity.ParkingLot;
import com.jhonmhergaco.smartpark.entity.ParkingRecord;
import com.jhonmhergaco.smartpark.enums.ParkingStatus;
import com.jhonmhergaco.smartpark.repository.ParkingLotRepository;
import com.jhonmhergaco.smartpark.repository.ParkingRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class ParkingScheduler {

    private final ParkingRecordRepository recordRepo;
    private final ParkingLotRepository lotRepo;

    public ParkingScheduler(ParkingRecordRepository recordRepo,
                            ParkingLotRepository lotRepo) {
        this.recordRepo = recordRepo;
        this.lotRepo = lotRepo;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void autoRemove() {

        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(15);

        List<ParkingRecord> records =
                recordRepo.findByStatusAndCheckInTimeBefore(ParkingStatus.PARKED, cutoff);

        for (ParkingRecord record : records) {
            record.setStatus(ParkingStatus.CHECKED_OUT);
            record.setCheckOutTime(LocalDateTime.now());

            ParkingLot lot = record.getParkingLot();
            lot.setOccupiedSpaces(lot.getOccupiedSpaces() - 1);

            recordRepo.save(record);
            lotRepo.save(lot);
        }
    }
}
