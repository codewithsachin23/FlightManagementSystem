package com.flightbookingsystem.checkinservice.dto;

import com.flightbookingsystem.checkinservice.model.CheckInStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Booking {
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
    private Long referenceId;
    @Enumerated(EnumType.STRING)
    private CheckInStatus checkInStatus;


}
