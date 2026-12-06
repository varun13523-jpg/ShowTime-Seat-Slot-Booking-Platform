package com.showtime.dto;

import com.showtime.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Request/response objects. Entities are never returned directly. */
public final class Dtos {
    private Dtos() {}

    public record RegisterReq(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password) {}
    public record LoginReq(@NotBlank String email, @NotBlank String password) {}
    public record AuthRes(String token, String name, String role) {}

    public record ShowRes(Long id, String title, String venue, String city, LocalDateTime startTime,
                          LocalDateTime endTime, BigDecimal basePrice, String status) {}
    public record SeatRes(Long id, String row, int number, String category, String status) {}
    public record VenueRes(Long id, String name, String city) {}

    public record HoldReq(@NotNull Long showId, @NotEmpty List<Long> showSeatIds) {}
    public record PayReq(Boolean success) {}
    public record BookingRes(Long id, Long showId, String showTitle, String status, BigDecimal totalAmount,
                             List<String> seats, long secondsLeft, LocalDateTime createdAt) {}

    public record ShowReq(@NotNull Long venueId, @NotBlank String title, @NotNull LocalDateTime startTime,
                          @NotNull LocalDateTime endTime, @NotNull @Positive BigDecimal basePrice, String status) {}
    public record StatsRes(BigDecimal revenue, long confirmedBookings, long bookedSeats, long totalSeats, double occupancyPercent) {}

    public static ShowRes show(Show s) {
        return new ShowRes(s.getId(), s.getTitle(), s.getVenue().getName(), s.getVenue().getCity(),
                s.getStartTime(), s.getEndTime(), s.getBasePrice(), s.getStatus());
    }

    public static SeatRes seat(ShowSeat s) {
        return new SeatRes(s.getId(), s.getSeat().getRowLabel(), s.getSeat().getSeatNumber(), s.getSeat().getCategory(), s.getStatus().name());
    }

    public static BookingRes booking(Booking b) {
        List<String> seats = b.getItems().stream()
                .map(i -> i.getShowSeat().getSeat().getRowLabel() + i.getShowSeat().getSeat().getSeatNumber()).toList();
        long left = 0;
        if (b.getStatus() == Booking.Status.HELD) {
            left = b.getItems().stream().map(i -> i.getShowSeat().getHoldExpiresAt()).filter(Objects::nonNull)
                    .min(Comparator.naturalOrder())
                    .map(t -> Math.max(0, Duration.between(LocalDateTime.now(), t).getSeconds())).orElse(0L);
        }
        return new BookingRes(b.getId(), b.getShow().getId(), b.getShow().getTitle(), b.getStatus().name(),
                b.getTotalAmount(), seats, left, b.getCreatedAt());
    }
}
