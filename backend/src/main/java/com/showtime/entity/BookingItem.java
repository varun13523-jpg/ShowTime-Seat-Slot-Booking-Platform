package com.showtime.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name = "booking_items") @Getter @Setter @NoArgsConstructor
public class BookingItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") private Booking booking;
    @ManyToOne(optional = false) @JoinColumn(name = "show_seat_id") private ShowSeat showSeat;
    private BigDecimal price;
}
