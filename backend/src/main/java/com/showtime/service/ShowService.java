package com.showtime.service;

import com.showtime.dto.Dtos;
import com.showtime.dto.Dtos.*;
import com.showtime.entity.*;
import com.showtime.exception.BusinessException;
import com.showtime.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowRepo shows;
    private final VenueRepo venues;
    private final SeatRepo seats;
    private final ShowSeatRepo showSeats;
    private final BookingRepo bookings;
    private final PaymentRepo payments;

    @Transactional(readOnly = true)
    public Page<ShowRes> search(String city, String title, LocalDate date, int page, int size) {
        LocalDateTime from = date == null ? LocalDateTime.now() : date.atStartOfDay();
        LocalDateTime to = date == null ? LocalDateTime.of(2999, 1, 1, 0, 0) : date.plusDays(1).atStartOfDay();
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("startTime"));
        return shows.search(city == null ? "" : city.trim(), title == null ? "" : title.trim(), from, to, p).map(Dtos::show);
    }

    @Transactional(readOnly = true)
    public List<SeatRes> seatMap(Long showId) {
        if (!shows.existsById(showId)) throw new BusinessException(HttpStatus.NOT_FOUND, "Show not found");
        return showSeats.findForMap(showId).stream().map(Dtos::seat).toList();
    }

    @Transactional
    public Show create(ShowReq r) {
        Venue v = venues.findById(r.venueId()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Venue not found"));
        if (!r.endTime().isAfter(r.startTime())) throw new BusinessException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
        Show s = new Show();
        s.setVenue(v); s.setTitle(r.title()); s.setStartTime(r.startTime()); s.setEndTime(r.endTime());
        s.setBasePrice(r.basePrice()); s.setStatus("ACTIVE");
        shows.save(s);
        // generate one show_seat per physical seat of the venue
        showSeats.saveAll(seats.findByVenueId(v.getId()).stream().map(seat -> {
            ShowSeat ss = new ShowSeat();
            ss.setShow(s); ss.setSeat(seat);
            return ss;
        }).toList());
        return s;
    }

    @Transactional
    public Show update(Long id, ShowReq r) {
        Show s = shows.findById(id).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Show not found"));
        if (!r.endTime().isAfter(r.startTime())) throw new BusinessException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
        s.setTitle(r.title()); s.setStartTime(r.startTime()); s.setEndTime(r.endTime()); s.setBasePrice(r.basePrice());
        if (r.status() != null) {
            if (!List.of("ACTIVE", "CANCELLED").contains(r.status())) throw new BusinessException(HttpStatus.BAD_REQUEST, "status must be ACTIVE or CANCELLED");
            s.setStatus(r.status());
        }
        return s;
    }

    @Transactional(readOnly = true)
    public StatsRes stats() {
        long booked = showSeats.countByStatus(ShowSeat.Status.BOOKED);
        long total = showSeats.count();
        BigDecimal revenue = payments.revenue();
        return new StatsRes(revenue, bookings.countByStatus(Booking.Status.CONFIRMED), booked, total,
                total == 0 ? 0 : Math.round(booked * 1000.0 / total) / 10.0);
    }

    @Transactional(readOnly = true)
    public List<VenueRes> venues() {
        return venues.findAll().stream().map(v -> new VenueRes(v.getId(), v.getName(), v.getCity())).toList();
    }
}
