package com.flightbookingsystem.checkinservice.feign;

import com.flightbookingsystem.checkinservice.dto.Booking;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "booking-service")
public interface BookingClient {

    @GetMapping("/bookings/searchBooking/{referenceID}")
    ResponseEntity<Booking> searchBooking(@PathVariable Long referenceID, @RequestHeader("Authorization") String token);

    @PutMapping("/bookings/updateCheckInStatus/{referenceID}")
    ResponseEntity<String> updateCheckInStatus(@PathVariable Long referenceID, @RequestHeader("Authorization") String token);
}