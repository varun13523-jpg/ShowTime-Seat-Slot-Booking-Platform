package com.showtime.repository;
import com.showtime.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface BookingRepo extends JpaRepository<Booking, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findForUpdate(@Param("id") Long id);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select distinct b from Booking b join b.items i where b.status = :st and i.showSeat.holdExpiresAt < :now")
    List<Booking> findExpiredHolds(@Param("st") Booking.Status st, @Param("now") LocalDateTime now);

    long countByStatus(Booking.Status status);
}
