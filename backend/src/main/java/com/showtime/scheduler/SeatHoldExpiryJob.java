package com.showtime.scheduler;

import com.showtime.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeatHoldExpiryJob {
    private final BookingService bookingService;

    @Scheduled(fixedRate = 60_000)
    public void releaseExpiredHolds() {
        int n = bookingService.releaseExpired();
        if (n > 0) log.info("Released {} expired hold(s)", n);
    }
}
