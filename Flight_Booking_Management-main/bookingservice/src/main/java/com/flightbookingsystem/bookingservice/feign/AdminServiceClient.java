package com.flightbookingsystem.bookingservice.feign;

import com.flightbookingsystem.bookingservice.model.Flight;
import com.flightbookingsystem.bookingservice.model.Seat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "admin-service")
public interface AdminServiceClient {

    @GetMapping("/seats/available/{flightId}")
    List<Seat> getAvailableSeats(@PathVariable Long flightId);
    @PutMapping("/seats/book/{seatId}")
    ResponseEntity<String> bookSeat(@PathVariable Long seatId,@RequestHeader("Authorization") String token);

    @PutMapping("/seats/cancel/{flightId}/{seatId}")
    public ResponseEntity<String> cancelBooking(@PathVariable Long flightId, @PathVariable Long seatId, @RequestHeader("Authorization") String token);

    @GetMapping("/flights/getflightdetails/{id}")
    public ResponseEntity<Flight> getFlightDetails(@PathVariable Long id);
}
