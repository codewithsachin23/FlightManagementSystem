package com.flightbookingsystem.adminservice.controller;

import com.flightbookingsystem.adminservice.feign.BookingClient;
import com.flightbookingsystem.adminservice.model.Booking;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.service.FlightManagementService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/flights")
@Slf4j
public class FlightManagementController {

    @Autowired
    private FlightManagementService flightManagementService;

    @Autowired
    BookingClient BookingClient;

    @GetMapping("/all")
    public ResponseEntity<List<Flight>> allFlight() {
        log.info("Fetching all flights.");
        return ResponseEntity.ok(flightManagementService.allFlight());
    }

    @GetMapping("/bookings/viewAllBooking/{flightId}")
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "admin-service", fallbackMethod = "getBooking")
    public ResponseEntity<List<Booking>> getAllBookings(@PathVariable Long flightId) {
        log.info("Fetching bookings for flightId: {}", flightId);
        String token = extractFromRequest();
        String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;

        ResponseEntity<List<Booking>> response = BookingClient.viewAllBooking(flightId, authHeader);
        log.debug("Booking service response: {}", response.getStatusCode());

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            log.info("Successfully retrieved bookings for flightId: {}", flightId);
            return ResponseEntity.ok(response.getBody());
        } else {
            log.warn("Failed to retrieve bookings. Status: {}", response.getStatusCode());
            return ResponseEntity.status(502).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(
            @RequestParam String departure,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.info("Searching flights from {} to {} on {}", departure, destination, date);
        List<Flight> flights = flightManagementService.searchFlights(departure, destination, date);
        return ResponseEntity.ok(flights);
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Flight> createFlight(@Valid @RequestBody Flight flight) {
        log.info("Creating new flight: {}", flight.getId());
        return new ResponseEntity<>(flightManagementService.createFlight(flight), HttpStatus.CREATED);
    }

    @PutMapping("/updated/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateFlight(@PathVariable Long id, @Valid @RequestBody Flight flight) {
        log.info("Updating flight with ID: {}", id);
        return new ResponseEntity<>(flightManagementService.updateFlight(id, flight), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteFlight(@PathVariable Long id) {
        log.warn("Deleting flight with ID: {}", id);
        return new ResponseEntity<>(flightManagementService.deleteFlight(id), HttpStatus.OK);
    }

    @GetMapping("/getflightdetails/{id}")
    public ResponseEntity<Flight> getFlightDetails(@PathVariable Long id) {
        log.info("Fetching details for flight ID: {}", id);
        return new ResponseEntity<>(flightManagementService.getFlightDetails(id), HttpStatus.OK);
    }

    public ResponseEntity<List<Booking>> getBooking(Exception e) {
        log.error("Fallback triggered due to: {}", e.getMessage());
        return ResponseEntity.ok(Collections.emptyList());
    }

    private String extractFromRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("Authorization");

            if (token != null) {
                return token;
            }
        }
        log.error("Authorization header not found");
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization header not found");
    }
}