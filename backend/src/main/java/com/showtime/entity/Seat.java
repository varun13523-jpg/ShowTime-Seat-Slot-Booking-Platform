package com.showtime.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name = "seats", uniqueConstraints = @UniqueConstraint(columnNames = {"venue_id", "row_label", "seat_number"}))
@Getter @Setter @NoArgsConstructor
public class Seat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "venue_id") private Venue venue;
    @Column(name = "row_label") private String rowLabel;
    @Column(name = "seat_number") private int seatNumber;
    private String category; // PREMIUM / REGULAR
}
