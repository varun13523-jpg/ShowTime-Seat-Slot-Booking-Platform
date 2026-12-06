package com.showtime.repository;
import com.showtime.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface ShowSeatRepo extends JpaRepository<ShowSeat, Long> {
    /** SELECT ... FOR UPDATE, ordered by id so concurrent requests lock in the same order (no deadlocks). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShowSeat s where s.show.id = :showId and s.id in :ids order by s.id")
    List<ShowSeat> lockAll(@Param("showId") Long showId, @Param("ids") List<Long> ids);

    @Query("select s from ShowSeat s join fetch s.seat where s.show.id = :showId order by s.seat.rowLabel, s.seat.seatNumber")
    List<ShowSeat> findForMap(@Param("showId") Long showId);

    long countByStatus(ShowSeat.Status status);
}
