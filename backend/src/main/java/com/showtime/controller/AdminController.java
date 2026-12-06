package com.showtime.controller;

import com.showtime.dto.Dtos;
import com.showtime.dto.Dtos.*;
import com.showtime.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final ShowService shows;

    @PostMapping("/shows")      public ShowRes create(@Valid @RequestBody ShowReq r) { return Dtos.show(shows.create(r)); }
    @PutMapping("/shows/{id}")  public ShowRes update(@PathVariable Long id, @Valid @RequestBody ShowReq r) { return Dtos.show(shows.update(id, r)); }
    @GetMapping("/stats")       public StatsRes stats() { return shows.stats(); }
    @GetMapping("/venues")      public List<VenueRes> venues() { return shows.venues(); }
}
