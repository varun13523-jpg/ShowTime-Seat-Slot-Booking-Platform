package com.showtime.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name = "bookings", indexes = @Index(columnList = "user_id")) @Getter @Setter @NoArgsConstructor
public class Booking {
    public enum Status { HELD, CONFIRMED, CANCELLED, EXPIRED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id") private User user;
    @ManyToOne(optional = false) @JoinColumn(name = "show_id") private Show show;
    @Enumerated(EnumType.STRING) private Status status = Status.HELD;
    private BigDecimal totalAmount;
    @Column(unique = true) private String idempotencyKey;
    private LocalDateTime createdAt = LocalDateTime.now();
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL) private List<BookingItem> items = new ArrayList<>();
}
