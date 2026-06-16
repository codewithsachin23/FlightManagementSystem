package com.flightbookingsystem.adminservice.service;

import com.flightbookingsystem.adminservice.exception.FlightNotFoundException;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import com.flightbookingsystem.adminservice.repository.FlightRepository;
import com.flightbookingsystem.adminservice.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class FlightManagementServiceTest {

    @InjectMocks
    private FlightManagementService service;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private SeatRepository seatRepository;

    private Flight flight;
    private Flight Updateflight;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        flight = new Flight();
        flight.setId(1L);
        flight.setAirline("Qatar Air");
        flight.setDeparture("mumbai");
        flight.setDestination("bhopal");
        flight.setDepartureDate(LocalDate.now());
        flight.setDepartureTime(LocalDateTime.now().plusHours(1));
        flight.setArrivalTime(LocalDateTime.now().plusHours(2));
        flight.setAvailableSeats(5);
        flight.setPrice(500.0);

        Updateflight= new Flight();
        Updateflight.setId(1L);
        Updateflight.setAirline("Air india");
        Updateflight.setDeparture("bhopal");
        Updateflight.setDestination("Rewa");
        Updateflight.setDepartureDate(LocalDate.now());
        Updateflight.setDepartureTime(LocalDateTime.now().plusHours(1));
        Updateflight.setArrivalTime(LocalDateTime.now().plusHours(2));
        Updateflight.setAvailableSeats(5);
        Updateflight.setPrice(500.0);
    }




    @Test
    void testAllFlight() {
        when(flightRepository.findAll()).thenReturn(List.of(flight));
        List<Flight> result = service.allFlight();
        assertEquals(1, result.size());
        verify(flightRepository).findAll();
    }

    @Test
    void testCreateFlightGeneratesSeats() {
        when(flightRepository.save(any())).thenReturn(flight);
        Flight created = service.createFlight(flight);
        assertNotNull(created);
        verify(flightRepository).save(flight);
        verify(seatRepository).saveAll(any());
    }

    @Test
    void testUpdateFlightSuccess_WithChangedData() throws FlightNotFoundException {

        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0)); // Return the updated argument

        Flight updated = service.updateFlight(1L, Updateflight);


        assertEquals("Air india", updated.getAirline());
        assertEquals("bhopal", updated.getDeparture());
        assertEquals("Rewa", updated.getDestination());
        assertEquals(5, updated.getAvailableSeats());
        assertEquals(500.0, updated.getPrice());
        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void testUpdateFlightNotFound() {
        when(flightRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(FlightNotFoundException.class, () -> service.updateFlight(99L, flight));
    }

    @Test
    void testDeleteFlightSuccess() throws FlightNotFoundException {
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        String response = service.deleteFlight(1L);
        assertEquals("Flight deleted successfully.", response);
        verify(flightRepository).delete(flight);
    }

    @Test
    void testDeleteFlightNotFound() {
        when(flightRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(FlightNotFoundException.class, () -> service.deleteFlight(99L));
    }

    @Test
    void testSearchFlights() {
        when(flightRepository.findByDepartureAndDestinationAndDepartureDate(any(), any(), any()))
                .thenReturn(List.of(flight));

        List<Flight> results = service.searchFlights("mumbai", "bhopal", LocalDate.now());
        assertEquals(1, results.size());
        verify(flightRepository).findByDepartureAndDestinationAndDepartureDate(any(), any(), any());
    }
}