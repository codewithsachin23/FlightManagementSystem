package com.flightbookingsystem.checkinservice.controllers;

import com.flightbookingsystem.checkinservice.dto.CheckInResponse;
import com.flightbookingsystem.checkinservice.feign.BookingClient;
import com.flightbookingsystem.checkinservice.model.CheckIn;
import com.flightbookingsystem.checkinservice.service.CheckInManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/check")
@Slf4j
public class CheckInManagementController {
    @Autowired
   private CheckInManagementService checkInManagementService;

    @Autowired
    private BookingClient bookingClient;

    @PostMapping("/checking/{referenceID}")
    public ResponseEntity<?> checkIn(@PathVariable Long referenceID){
        return checkInManagementService.checkIn(referenceID);
    }

    @GetMapping("/getAllCheckIn/{userEmail}")
    public ResponseEntity<List<CheckIn>> getAllCheckInTicket(@PathVariable String userEmail){
        return new ResponseEntity<>(checkInManagementService.getAllCheckInTicket(userEmail), HttpStatus.OK);
    }

    @GetMapping("/getByReferenceID/{referenceID}")
    public ResponseEntity<CheckIn> getByReferenceID(@PathVariable Long referenceID){
        System.out.println("Check in By reference");
        return new ResponseEntity<>(checkInManagementService.getByReferenceID(referenceID), HttpStatus.OK);
    }


}