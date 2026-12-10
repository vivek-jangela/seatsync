package com.seatsync.backend.config;

import com.seatsync.backend.service.SeatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeatLockCleanupJob {
    private final SeatService seatService;

    @Scheduled(fixedDelay = 30_000)
    public void releaseExpiredLocks() {
        try {
            int n = seatService.releaseExpiredLocks();
            if (n > 0) log.info("Released {} expired seat locks", n);
        } catch (OptimisticLockingFailureException e) {
            log.warn("Seat changed while releasing locks, will retry in next run");
        }
    }
}