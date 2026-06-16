package com.flightbookingsystem.bookingservice.model;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name ="booking")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long flightId;
    private String seatNumber;
    private String status;
    private double price;
}
