package com.flightbookingsystem.adminservice.feign;

import com.flightbookingsystem.adminservice.model.Booking;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "booking-service")
public interface BookingClient {
     @GetMapping("bookings/viewAllBooking/{flightId}")
     ResponseEntity<List<Booking>> viewAllBooking(@PathVariable Long flightId, @RequestHeader("Authorization") String token);
}
