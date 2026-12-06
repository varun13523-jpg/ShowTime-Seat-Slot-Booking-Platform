package com.showtime;

import com.showtime.entity.User;
import com.showtime.exception.BusinessException;
import com.showtime.repository.*;
import com.showtime.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ConcurrentBookingTest {
    @Autowired BookingService bookingService;
    @Autowired ShowSeatRepo showSeats;
    @Autowired ShowRepo shows;
    @Autowired UserRepo users;

    @Test
    void hundredThreadsOneSeat_exactlyOneWins() throws Exception {
        Long showId = shows.findAll().get(0).getId();
        Long seatId = showSeats.findForMap(showId).get(0).getId();
        Long userId = users.findByEmail("user@showtime.com").map(User::getId).orElseThrow();

        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger(), conflict = new AtomicInteger();
        List<Future<?>> fs = new java.util.ArrayList<>();
        for (int i = 0; i < threads; i++) {
            fs.add(pool.submit(() -> {
                try {
                    start.await();
                    bookingService.hold(userId, showId, List.of(seatId));
                    ok.incrementAndGet();
                } catch (BusinessException | org.springframework.orm.ObjectOptimisticLockingFailureException e) {
                    conflict.incrementAndGet();
                } catch (InterruptedException ignored) { }
            }));
        }
        start.countDown();
        for (Future<?> f : fs) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println("RESULT -> success=" + ok + ", rejected=" + conflict);
        assertEquals(1, ok.get(), "exactly one request must win the seat");
        assertEquals(threads - 1, conflict.get());
    }
}
