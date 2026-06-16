package com.flightbookingsystem.bookingservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckIn {
    private Long id;
    private Long referenceId;
    private Long flightId;
    private String flightName;
    private String departure;
    private String destination;
    private Long seatId;
    private String seatNumber;
    private String passengerName;
    private int age;
    private String gender;
    private String userEmail;
    private LocalDateTime checkInTime;
    @Enumerated(EnumType.STRING)
    private CheckInStatus checkInStatus;
    private String boardingPassId;
}
