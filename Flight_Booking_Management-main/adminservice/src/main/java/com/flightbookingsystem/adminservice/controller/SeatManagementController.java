package com.flightbookingsystem.adminservice.controller;

import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.service.SeatManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seats")
@Slf4j
public class SeatManagementController {
  @Autowired
  private SeatManagementService seatManagementService;

  @GetMapping("/{flight_id}")
  public ResponseEntity<List<Seat>> getSeatsByFlight(@PathVariable("flight_id") Long id) {
    log.info("Fetching seats for flight ID: {}", id);
    return new ResponseEntity<>(seatManagementService.getSeatsByFlight(id), HttpStatus.OK);
  }

  @GetMapping("/available/{flight_id}")
  public ResponseEntity<List<Seat>> getAvailableSeats(@PathVariable Long flight_id) {
    log.info("Retrieving available seats for flight ID: {}", flight_id);
    return new ResponseEntity<>(seatManagementService.getAvailableSeats(flight_id), HttpStatus.OK);
  }

  @PutMapping("/book/{seatId}")
  @PreAuthorize("hasRole('PASSENGER')")
  public ResponseEntity<String> bookSeat(@PathVariable Long seatId) {
    log.info("Booking seat with ID: {}", seatId);
    return new ResponseEntity<>(seatManagementService.bookSeat(seatId), HttpStatus.OK);
  }

  @PutMapping("/cancel/{flightId}/{seatId}")
  @PreAuthorize("hasRole('PASSENGER')")
  public ResponseEntity<String> cancelBooking(@PathVariable("flightId") Long flightId, @PathVariable("seatId") Long seatId) {
    log.info("Cancelling booking for seat ID: {} on flight ID: {}", seatId, flightId);
    return new ResponseEntity<>(seatManagementService.cancelBooking(flightId, seatId), HttpStatus.OK);
  }

  @GetMapping("/details/{seatId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Seat> getSeatDetails(@PathVariable Long seatId) {
    log.info("Fetching seat details for ID: {}", seatId);
    return new ResponseEntity<>(seatManagementService.getSeatDetails(seatId), HttpStatus.OK);
  }
}