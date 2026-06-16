package com.flightbookingsystem.checkinservice.service;

import com.flightbookingsystem.checkinservice.dto.Booking;
import com.flightbookingsystem.checkinservice.dto.BookingStatus;
import com.flightbookingsystem.checkinservice.dto.CheckInResponse;
import com.flightbookingsystem.checkinservice.exception.CheckInAlreadyDoneException;
import com.flightbookingsystem.checkinservice.feign.BookingClient;
import com.flightbookingsystem.checkinservice.model.CheckIn;
import com.flightbookingsystem.checkinservice.model.CheckInStatus;
import com.flightbookingsystem.checkinservice.repository.CheckInRepo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class CheckInManagementService {

    @Autowired
    CheckInRepo checkInRepo;

    @Autowired
    BookingClient bookingClient;

    public ResponseEntity<?> checkIn(Long referenceID) throws CheckInAlreadyDoneException {
        log.info("Check-in attempt for reference ID: {}", referenceID);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<CheckIn> checkInData = checkInRepo.findByReferenceId(referenceID);
        if (checkInData.isPresent()) {
            log.info("Passenger already checked in for reference ID: {}", referenceID);
            return ResponseEntity.ok("Check In Already for this Booking ID"+referenceID);
        } else {
            String token = extractFromRequest();
            String authHeader = token.startsWith("Bearer ") ? token : " Bearer " + token;
            Booking booking = bookingClient.searchBooking(referenceID, authHeader).getBody();

            if (booking == null || booking.getStatus() == BookingStatus.CANCELLED) {
                log.warn("Booking not found or already cancelled for reference ID: {}", referenceID);
               throw new CheckInAlreadyDoneException("Booking not found or already cancelled");
            }
            if (!booking.getUserEmail().equals(username)) {
                log.warn("This is not user Booking");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your booking");
            }


            String boardingPassId = "BOARDING" + referenceID;
            CheckIn checkIn = new CheckIn();

            checkIn.setReferenceId(booking.getReferenceId());
            checkIn.setFlightId(booking.getFlightId());
            checkIn.setFlightName(booking.getFlightName());
            checkIn.setDeparture(booking.getDeparture());
            checkIn.setDestination(booking.getDestination());
            checkIn.setSeatId(booking.getSeatId());
            checkIn.setSeatNumber(booking.getSeatNumber());
            checkIn.setPassengerName(booking.getPassengerName());
            checkIn.setAge(booking.getAge());
            checkIn.setUserEmail(booking.getUserEmail());
            checkIn.setGender(booking.getGender());
            checkIn.setCheckInTime(LocalDateTime.now());
            checkIn.setCheckInStatus(CheckInStatus.CHECKED_IN);
            checkIn.setBoardingPassId(boardingPassId);

            CheckIn saved = checkInRepo.save(checkIn);
            log.info("Check-in successful for reference ID: {} — Boarding Pass: {}", referenceID, boardingPassId);

            CheckInResponse response = new CheckInResponse();
            response.setCheckInId(saved.getId());
            response.setPassengerName(saved.getPassengerName());
            response.setAge(saved.getAge());
            response.setGender(saved.getGender());
            response.setFlightId(saved.getFlightId());
            response.setFlightName(saved.getFlightName());
            response.setDeparture(saved.getDeparture());
            response.setDestination(saved.getDestination());
            response.setSeatNumber(saved.getSeatNumber());
            response.setCheckInTime(saved.getCheckInTime());
            response.setStatus(saved.getCheckInStatus());
            response.setBoardingPass(boardingPassId);
            bookingClient.updateCheckInStatus(referenceID,authHeader);
            return ResponseEntity.ok(response);
        }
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
        log.error("Authorization header missing in request");
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization header not found");
    }

    public List<CheckIn> getAllCheckInTicket(String userEmail) {
     List<CheckIn> ch =checkInRepo.findByUserEmail(userEmail);
     return ch;
    }

    public CheckIn getByReferenceID(Long referenceID) {
       return checkInRepo.findByReferenceId(referenceID).get();
    }
}