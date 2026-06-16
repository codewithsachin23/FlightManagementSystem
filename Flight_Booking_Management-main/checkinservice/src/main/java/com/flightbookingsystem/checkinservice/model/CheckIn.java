package com.flightbookingsystem.checkinservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "checkin")
@Data
@AllArgsConstructor
@NoArgsConstructor

public class CheckIn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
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
