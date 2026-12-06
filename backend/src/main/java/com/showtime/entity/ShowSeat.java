package com.showtime.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/** One row per seat per show. The heart of the system. */
@Entity
@Table(name = "show_seats",
       uniqueConstraints = @UniqueConstraint(columnNames = {"show_id", "seat_id"}),
       indexes = @Index(columnList = "show_id,status"))
@Getter @Setter @NoArgsConstructor
public class ShowSeat {
    public enum Status { AVAILABLE, HELD, BOOKED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "show_id") private Show show;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "seat_id") private Seat seat;
    @Enumerated(EnumType.STRING) private Status status = Status.AVAILABLE;
    private Long heldBy;
    private LocalDateTime holdExpiresAt;
    @Version private Long version; // optimistic lock
}
