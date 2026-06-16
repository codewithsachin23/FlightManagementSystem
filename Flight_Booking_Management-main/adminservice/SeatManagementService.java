package com.flightbookingsystem.adminservice.service;

import com.flightbookingsystem.adminservice.exception.SeatNotFoundException;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import com.flightbookingsystem.adminservice.repository.SeatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
@Slf4j
public class SeatManagementService {
    @Autowired
    private SeatRepository seatRepository;

    public List<Seat> getSeatsByFlight(Long id) {
        log.info("Fetching seats for flight ID: {}", id);
        List<Seat> seats = seatRepository.findByFlightId(id);
        return seats;
    }

    public List<Seat> getAvailableSeats(Long flightId) {
        log.info("Retrieving available seats for flight ID: {}", flightId);
        List<Seat> availableSeats = seatRepository.findByFlightIdAndStatus(flightId, SeatStatus.AVAILABLE);
        return availableSeats;
    }

    public String bookSeat(Long seatId) throws SeatNotFoundException {
        log.info("Attempting to book seat ID: {}", seatId);
        Seat seat = seatRepository.findById(seatId).orElseThrow(() -> {
            log.warn("Seat not found: {}", seatId);
            return new SeatNotFoundException("Seat Not Found");
        });
        if (seat.getStatus() == SeatStatus.AVAILABLE) {
            seat.setStatus(SeatStatus.BOOKED);
            seatRepository.save(seat);
            log.info("Seat {} booked successfully.", seatId);
            return "Seat booked successfully.";
        }
        log.info("Seat {} is already booked.", seatId);
        return "Seat is already booked.";
    }

    public Seat getSeatDetails(Long seatId) throws SeatNotFoundException {
        log.info("Fetching details for seat ID: {}", seatId);
        Seat seat = seatRepository.findById(seatId).orElseThrow(() -> {
            log.warn("Seat not found: {}", seatId);
            return new SeatNotFoundException("Seat not found");
        });
        return seat;
    }

    public String cancelBooking(Long flightID, Long seatId) {
        log.info("Attempting to cancel booking for seat ID: {} on flight ID: {}", seatId, flightID);
        List<Seat> seats = seatRepository.findByFlightId(flightID);
        for (Seat seat : seats) {
            if (seat.getId().equals(seatId)) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seatRepository.save(seat);
                log.info("Seat {} cancelled successfully.", seatId);
                return "Seat cancelled successfully.";
            }
        }
        log.warn("Seat {} not found for cancellation on flight ID: {}", seatId, flightID);
        return "Seat not Found";
    }
}