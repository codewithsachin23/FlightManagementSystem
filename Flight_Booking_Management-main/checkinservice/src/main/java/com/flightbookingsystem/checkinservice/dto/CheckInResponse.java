package com.flightbookingsystem.checkinservice.dto;

import com.flightbookingsystem.checkinservice.model.CheckIn;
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
public class CheckInResponse {
    private Long checkInId;
    private String passengerName;
    private int age;
    private String gender;
    private Long flightId;
    private String flightName;
    private String departure;
    private String destination;
    private String seatNumber;
    private LocalDateTime checkInTime;
    private String boardingPass;
    @Enumerated(EnumType.STRING)
    private CheckInStatus status;
}
