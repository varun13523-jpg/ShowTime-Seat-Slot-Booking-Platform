package com.showtime.controller;

import com.showtime.dto.Dtos.*;
import com.showtime.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {
    private final ShowService shows;

    @GetMapping
    public Page<ShowRes> search(@RequestParam(required = false) String city,
                                @RequestParam(required = false) String title,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "6") int size) {
        return shows.search(city, title, date, page, size);
    }

    @GetMapping("/{id}/seats")
    public List<SeatRes> seats(@PathVariable Long id) { return shows.seatMap(id); }
}
