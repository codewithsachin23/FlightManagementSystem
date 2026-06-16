package com.flightbookingsystem.adminservice.service;

import com.flightbookingsystem.adminservice.exception.FlightNotFoundException;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import com.flightbookingsystem.adminservice.repository.FlightRepository;
import com.flightbookingsystem.adminservice.repository.SeatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class FlightManagementService {

    @Autowired
    private FlightRepository flightRepository;
    @Autowired
    SeatRepository seatRepository;

    public List<Flight> allFlight() {
        log.info("Fetching all available flights.");
        return flightRepository.findAll();
    }

    public Flight createFlight(Flight flight) {
        log.info("Creating flight: {}", flight.getId());
        Flight savedFlight = flightRepository.save(flight);
        List<Seat> seats = generateSeats(savedFlight);
        seatRepository.saveAll(seats);
        log.info("Flight created with ID: {} and {} seats initialized.", savedFlight.getId(), seats.size());
        return savedFlight;
    }

    public Flight updateFlight(Long id, Flight updatedDetails) throws FlightNotFoundException {
        log.info("Updating flight with ID: {}", id);
        Flight existingFlight = flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException("FLight not found for this Flight Id" + id));
        existingFlight.setAirline(updatedDetails.getAirline());
        existingFlight.setDeparture(updatedDetails.getDeparture());
        existingFlight.setDestination(updatedDetails.getDestination());
        existingFlight.setDepartureDate(updatedDetails.getDepartureDate());
        existingFlight.setDepartureTime(updatedDetails.getDepartureTime());
        existingFlight.setArrivalTime(updatedDetails.getArrivalTime());
        existingFlight.setAvailableSeats(updatedDetails.getAvailableSeats());
        existingFlight.setPrice(updatedDetails.getPrice());
        Flight updatedFlight = flightRepository.save(existingFlight);
        log.info("Flight ID: {} updated successfully.", id);
        return updatedFlight;
    }

    public List<Flight> searchFlights(String departure, String destination, LocalDate date) {
        log.info("Searching flights from {} to {} on {}", departure, destination, date);
        return flightRepository.findByDepartureAndDestinationAndDepartureDate(departure, destination, date);
    }

    @Transactional
    public String deleteFlight(Long id) throws FlightNotFoundException {
        log.warn("Attempting to delete flight with ID: {}", id);
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException("FLight not found for this Flight Id" + id));
        flightRepository.delete(flight);
        log.info("Flight with ID: {} deleted successfully.", id);
        return "Flight deleted successfully.";
    }

    private List<Seat> generateSeats(Flight flight) {
        int totalSeats = flight.getAvailableSeats();
        int rows = (int) Math.ceil((double) totalSeats / 6);
        List<Seat> seats = new ArrayList<>();

        for (int row = 1; row <= rows; row++) {
            for (char col = 'A'; col <= 'F'; col++) {
                int seatIndex = (row - 1) * 6 + (col - 'A' + 1);
                if (seatIndex > totalSeats) break;

                Seat seat = Seat.builder()
                        .seatNumber(row + String.valueOf(col))
                        .status(SeatStatus.AVAILABLE)
                        .price(flight.getPrice())
                        .flight(flight)
                        .build();

                seats.add(seat);
            }
        }

        log.debug("Generated {} seats for flight ID: {}", seats.size(), flight.getId());
        return seats;
    }

    public Flight getFlightDetails(Long id) throws FlightNotFoundException {
        log.info("Fetching details for flight ID: {}", id);
        return flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException("Flight not found: " + id));
    }
}