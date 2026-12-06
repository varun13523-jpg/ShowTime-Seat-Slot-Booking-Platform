package com.showtime.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name = "payments") @Getter @Setter @NoArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    private BigDecimal amount;
    private String status; // SUCCESS / FAILED / REFUNDED
    private String txnRef;
    private LocalDateTime createdAt = LocalDateTime.now();
}
