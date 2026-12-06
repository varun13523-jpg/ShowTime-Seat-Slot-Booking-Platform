package com.showtime.repository;
import com.showtime.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface SeatRepo extends JpaRepository<Seat, Long> {
    List<Seat> findByVenueId(Long venueId);
}
