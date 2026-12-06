package com.showtime.config;

import com.showtime.dto.Dtos.ShowReq;
import com.showtime.entity.*;
import com.showtime.repository.*;
import com.showtime.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Creates demo users, a venue with 40 seats and two shows on first run. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepo users;
    private final VenueRepo venues;
    private final SeatRepo seats;
    private final ShowService shows;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        users.save(user("Admin", "admin@showtime.com", "admin123", "ADMIN"));
        users.save(user("Demo User", "user@showtime.com", "user123", "USER"));

        Venue v = new Venue();
        v.setName("PVR Orion"); v.setCity("Bengaluru"); v.setAddress("Rajajinagar, Bengaluru");
        venues.save(v);
        for (String row : new String[]{"A", "B", "C", "D", "E"})
            for (int n = 1; n <= 8; n++) {
                Seat s = new Seat();
                s.setVenue(v); s.setRowLabel(row); s.setSeatNumber(n);
                s.setCategory(row.compareTo("B") <= 0 ? "PREMIUM" : "REGULAR");
                seats.save(s);
            }
        LocalDate d = LocalDate.now().plusDays(1);
        shows.create(new ShowReq(v.getId(), "Interstellar (Re-release)", d.atTime(LocalTime.of(18, 0)), d.atTime(LocalTime.of(21, 0)), new BigDecimal("250"), null));
        shows.create(new ShowReq(v.getId(), "Standup Night Live", d.plusDays(1).atTime(LocalTime.of(20, 0)), d.plusDays(1).atTime(LocalTime.of(22, 0)), new BigDecimal("399"), null));
    }

    private User user(String name, String email, String pw, String role) {
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPasswordHash(encoder.encode(pw)); u.setRole(role);
        return u;
    }
}
