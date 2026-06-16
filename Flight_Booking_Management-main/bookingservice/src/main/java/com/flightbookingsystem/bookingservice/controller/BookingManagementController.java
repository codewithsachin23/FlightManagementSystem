package com.flightbookingsystem.bookingservice.controller;

import com.flightbookingsystem.bookingservice.model.Booking;
import com.flightbookingsystem.bookingservice.model.BookingRequest;
import com.flightbookingsystem.bookingservice.model.EmailRequest;
import com.flightbookingsystem.bookingservice.model.PaymentResponse;
import com.flightbookingsystem.bookingservice.service.BookingManagementService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/bookings")
@Slf4j
public class BookingManagementController {
    @Autowired
    private BookingManagementService bookingService;

    @GetMapping("/viewAllBooking/{flightId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> viewAllBooking(@PathVariable Long flightId) {
        log.info("Fetching all bookings for flight ID: {}", flightId);
        return ResponseEntity.ok(bookingService.viewAllBooking(flightId));
    }

    @GetMapping("/searchBooking/{referenceID}")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Booking> searchBooking(@PathVariable("referenceID") Long referenceID) {
        log.info("Searching booking with reference ID: {}", referenceID);
        return bookingService.searchBooking(referenceID);
    }

    @PostMapping("/{flightId}")
    @PreAuthorize("hasRole('PASSENGER')")
    @CircuitBreaker(name = "booking-service", fallbackMethod = "getAllSeats")
    public ResponseEntity<List<PaymentResponse>> bookSeats(
            @PathVariable Long flightId,
            @RequestBody List<BookingRequest> bookingRequests) {
        log.info("Booking request received for flight ID: {} with {} seat(s)", flightId, bookingRequests.size());
        return bookingService.createBooking(flightId, bookingRequests);
    }

    @PutMapping("/bookingCancel/{referenceID}")
    @PreAuthorize("hasRole('PASSENGER')")
    @CircuitBreaker(name = "booking-service", fallbackMethod = "cancelSeat")
    public ResponseEntity<String> CancelBooking(@PathVariable Long referenceID) {
        log.info("Cancellation request received for booking with reference ID: {}", referenceID);
        return new ResponseEntity<>(bookingService.CancelBooking(referenceID), HttpStatus.OK);
    }

    public ResponseEntity<List<PaymentResponse>> getAllSeats(Long flightId, List<BookingRequest> bookingRequests, Exception e) {
        log.warn("Fallback triggered for booking seats on flight ID: {} — reason: {}", flightId, e.getMessage());
        return ResponseEntity.ok(Collections.emptyList());
    }

    public ResponseEntity<String> cancelSeat(Long referenceID, Exception e) {
        log.error("Fallback triggered for cancel booking — reference ID: {}, reason: {}", referenceID, e.getMessage());
        return ResponseEntity.ok("Booking cancellation failed. Please try again later");
    }

    @GetMapping("/success")
    public ResponseEntity<List<EmailRequest>> updateBookingStatus(@RequestParam List<Long> referenceIds) {
        log.info("Updating booking status for reference IDs: {}", referenceIds);
        return new ResponseEntity<>(bookingService.success(referenceIds),HttpStatus.OK);
    }

    @GetMapping("/getBookingByUser/{userEmail}")
    @PreAuthorize("hasRole('PASSENGER','ADMIN')")
    public ResponseEntity<List<Booking>> getBookingByUser(@PathVariable String userEmail){
        log.info("Try to getting booking by User");
        return new ResponseEntity<>(bookingService.getBookingByUser(userEmail),HttpStatus.OK);
    }
    @PutMapping("/updateCheckInStatus/{referenceID}")
    public ResponseEntity<String>updateCheckInStatus(@PathVariable Long referenceID){
        return new ResponseEntity<>(bookingService.updateCheckInStatus(referenceID),HttpStatus.OK);
    }


}