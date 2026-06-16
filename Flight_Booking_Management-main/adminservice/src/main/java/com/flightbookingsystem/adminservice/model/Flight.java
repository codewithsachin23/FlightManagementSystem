package com.flightbookingsystem.adminservice.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "flights")
@Getter
@Setter
@AllArgsConstructor

public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Airline name is required")
    private String airline;

    @NotBlank(message = "Departure location is required")
    private String departure;

    @NotBlank(message = "Destination location is required")
    private String destination;

    @FutureOrPresent(message = "Departure date must be today or in the future")
    private LocalDate departureDate;

    @FutureOrPresent(message = "Departure time must be today or in the future")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time is required")
    @Future(message = "Arrival time must be in the future")
    private LocalDateTime arrivalTime;

    @Min(value = 50, message = "There must be at least 1 available seat")
    private int availableSeats;

    @Min(value = 0,message = "Price must be greater than 0")
    private double price;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Seat> seats;

    public Flight() {
        this.seats = new ArrayList<>();
    }

}
