package com.showtime.controller;

import com.showtime.dto.Dtos;
import com.showtime.dto.Dtos.*;
import com.showtime.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookings;

    @PostMapping("/hold")
    public BookingRes hold(@AuthenticationPrincipal Long userId, @Valid @RequestBody HoldReq r) {
        return Dtos.booking(bookings.hold(userId, r.showId(), r.showSeatIds()));
    }

    @PostMapping("/{id}/pay")
    public BookingRes pay(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                          @RequestHeader(value = "Idempotency-Key", required = false) String key,
                          @RequestBody(required = false) PayReq body) {
        boolean success = body == null || body.success() == null || body.success();
        return Dtos.booking(bookings.pay(userId, id, key, success));
    }

    @PostMapping("/{id}/cancel")
    public BookingRes cancel(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return Dtos.booking(bookings.cancel(userId, id));
    }

    @GetMapping("/my")
    public List<BookingRes> my(@AuthenticationPrincipal Long userId) {
        return bookings.myBookings(userId).stream().map(Dtos::booking).toList();
    }
}
