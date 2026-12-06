package com.showtime.repository;
import com.showtime.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface PaymentRepo extends JpaRepository<Payment, Long> {
    Optional<Payment> findFirstByBookingIdAndStatus(Long bookingId, String status);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.status = 'SUCCESS'")
    BigDecimal revenue();
}
