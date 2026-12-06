package com.showtime.repository;
import com.showtime.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface ShowRepo extends JpaRepository<Show, Long> {
    @Query("select s from Show s where s.status = 'ACTIVE' " +
           "and (:city = '' or lower(s.venue.city) = lower(:city)) " +
           "and (:title = '' or lower(s.title) like lower(concat('%', :title, '%'))) " +
           "and s.startTime >= :from and s.startTime < :to")
    Page<Show> search(@Param("city") String city, @Param("title") String title,
                      @Param("from") LocalDateTime from, @Param("to") LocalDateTime to, Pageable pageable);
}
