
package com.flightbookingsystem.bookingservice.model;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String flightName;
    private Long flightId;
    private String departure;
    private String destination;
    private String passengerName;
    private int age;
    private String gender;
    private String userEmail;
    private LocalDateTime bookingDateTime;
    private Long seatId;
    private String seatNumber;
    private double price;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    @Column(unique = true, nullable = false)
    private Long referenceId;
    @Enumerated(EnumType.STRING)
    private CheckInStatus checkInStatus;

}
