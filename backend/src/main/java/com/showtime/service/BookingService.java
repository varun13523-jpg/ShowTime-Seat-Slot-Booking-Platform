package com.showtime.service;

import com.showtime.entity.*;
import com.showtime.exception.BusinessException;
import com.showtime.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final ShowSeatRepo seatRepo;
    private final BookingRepo bookingRepo;
    private final UserRepo userRepo;
    private final ShowRepo showRepo;
    private final PaymentRepo paymentRepo;
    @Value("${app.hold-minutes}") private int holdMinutes;

    private static String label(ShowSeat s) { return s.getSeat().getRowLabel() + s.getSeat().getSeatNumber(); }

    private static void release(ShowSeat s) {
        s.setStatus(ShowSeat.Status.AVAILABLE);
        s.setHeldBy(null);
        s.setHoldExpiresAt(null);
    }

    /** HOLD: pessimistic row lock (SELECT ... FOR UPDATE) so a second request waits, then sees HELD and fails. */
    @Transactional
    public Booking hold(Long userId, Long showId, List<Long> showSeatIds) {
        Show show = showRepo.findById(showId).filter(s -> "ACTIVE".equals(s.getStatus()))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Show not found"));
        List<Long> ids = showSeatIds.stream().distinct().sorted().toList();
        if (ids.size() > 10) throw new BusinessException(HttpStatus.BAD_REQUEST, "You can hold at most 10 seats");

        List<ShowSeat> seats = seatRepo.lockAll(showId, ids);          // FOR UPDATE
        if (seats.size() != ids.size()) throw new BusinessException(HttpStatus.NOT_FOUND, "Invalid seat selection");

        LocalDateTime expiry = LocalDateTime.now().plusMinutes(holdMinutes);
        Booking b = new Booking();
        b.setUser(userRepo.getReferenceById(userId));
        b.setShow(show);
        b.setStatus(Booking.Status.HELD);
        for (ShowSeat s : seats) {
            if (s.getStatus() != ShowSeat.Status.AVAILABLE)
                throw new BusinessException(HttpStatus.CONFLICT, "Seat " + label(s) + " is no longer available");
            s.setStatus(ShowSeat.Status.HELD);
            s.setHeldBy(userId);
            s.setHoldExpiresAt(expiry);
            BookingItem it = new BookingItem();
            it.setBooking(b); it.setShowSeat(s); it.setPrice(show.getBasePrice());
            b.getItems().add(it);
        }
        b.setTotalAmount(show.getBasePrice().multiply(BigDecimal.valueOf(seats.size())));
        return bookingRepo.save(b);
    }

    /** PAY (mock). Idempotent: repeating the call for a CONFIRMED booking returns it unchanged. */
    @Transactional
    public Booking pay(Long userId, Long bookingId, String idempotencyKey, boolean success) {
        Booking b = ownedForUpdate(userId, bookingId);
        if (b.getStatus() == Booking.Status.CONFIRMED) return b;          // double-click / retry -> same result
        if (b.getStatus() != Booking.Status.HELD)
            throw new BusinessException(HttpStatus.CONFLICT, "Booking is " + b.getStatus() + ", cannot pay");
        LocalDateTime now = LocalDateTime.now();
        if (b.getItems().stream().anyMatch(i -> i.getShowSeat().getHoldExpiresAt() == null || i.getShowSeat().getHoldExpiresAt().isBefore(now)))
            throw new BusinessException(HttpStatus.CONFLICT, "Your hold has expired. Please select seats again.");

        Payment p = new Payment();
        p.setBooking(b); p.setAmount(b.getTotalAmount()); p.setTxnRef(UUID.randomUUID().toString());
        if (!success) {                                                    // payment failed -> release seats
            p.setStatus("FAILED");
            paymentRepo.save(p);
            b.getItems().forEach(i -> release(i.getShowSeat()));
            b.setStatus(Booking.Status.CANCELLED);
            return b;
        }
        p.setStatus("SUCCESS");
        paymentRepo.save(p);
        for (BookingItem i : b.getItems()) {
            ShowSeat s = i.getShowSeat();
            s.setStatus(ShowSeat.Status.BOOKED);
            s.setHoldExpiresAt(null);
        }
        b.setIdempotencyKey(idempotencyKey);                               // UNIQUE column = DB-level duplicate guard
        b.setStatus(Booking.Status.CONFIRMED);
        return b;
    }

    @Transactional
    public Booking cancel(Long userId, Long bookingId) {
        Booking b = ownedForUpdate(userId, bookingId);
        if (b.getStatus() != Booking.Status.CONFIRMED && b.getStatus() != Booking.Status.HELD)
            throw new BusinessException(HttpStatus.CONFLICT, "Booking is " + b.getStatus() + ", cannot cancel");
        if (b.getStatus() == Booking.Status.CONFIRMED)
            paymentRepo.findFirstByBookingIdAndStatus(b.getId(), "SUCCESS").ifPresent(p -> p.setStatus("REFUNDED"));
        b.getItems().forEach(i -> release(i.getShowSeat()));
        b.setStatus(Booking.Status.CANCELLED);
        return b;
    }

    @Transactional(readOnly = true)
    public List<Booking> myBookings(Long userId) {
        List<Booking> list = bookingRepo.findByUserIdOrderByCreatedAtDesc(userId);
        list.forEach(b -> b.getItems().size()); // init lazy collection
        return list;
    }

    /** Called by the scheduler: HELD bookings whose hold ran out -> EXPIRED, seats -> AVAILABLE. */
    @Transactional
    public int releaseExpired() {
        List<Booking> expired = bookingRepo.findExpiredHolds(Booking.Status.HELD, LocalDateTime.now());
        for (Booking b : expired) {
            b.getItems().forEach(i -> release(i.getShowSeat()));
            b.setStatus(Booking.Status.EXPIRED);
        }
        return expired.size();
    }

    private Booking ownedForUpdate(Long userId, Long bookingId) {
        Booking b = bookingRepo.findForUpdate(bookingId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!b.getUser().getId().equals(userId)) throw new BusinessException(HttpStatus.NOT_FOUND, "Booking not found");
        return b;
    }
}
