package com.flightbookingsystem.adminservice.controller;

import com.flightbookingsystem.adminservice.feign.BookingClient;
import com.flightbookingsystem.adminservice.model.Booking;
import com.flightbookingsystem.adminservice.model.BookingStatus;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.service.FlightManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FlightManagementControllerTest {

    @InjectMocks
    private FlightManagementController controller;

    @Mock
    private FlightManagementService flightService;

    @Mock
    private BookingClient bookingClient;

    private Flight flight;
    private Booking booking;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        flight = new Flight();
        flight.setId(1L);
        flight.setAirline("IndiGo");
        flight.setDeparture("Delhi");
        flight.setDestination("Mumbai");
        flight.setDepartureDate(LocalDate.of(2025, 6, 25));
        flight.setAvailableSeats(150);
        flight.setPrice(4200.0);


        Booking booking = new Booking();
        booking.setFlightId(1L);
        booking.setPassengerName("Amit Kumar");
        booking.setAge(30);
        booking.setGender("Male");
        booking.setSeatId(101L);
        booking.setSeatNumber("12A");
        booking.setPrice(4500.0);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setReferenceId("REF123456");

// assuming Booking has an id
    }

    @Test
    void testAllFlightReturnsFlights() {
        when(flightService.allFlight()).thenReturn(List.of(flight));

        ResponseEntity<List<Flight>> response = controller.allFlight();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(flightService).allFlight();
    }

    @Test
    void testCreateFlightReturnsCreated() {
        when(flightService.createFlight(flight)).thenReturn(flight);

        ResponseEntity<Flight> response = controller.createFlight(flight);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(flight, response.getBody());
        verify(flightService).createFlight(flight);
    }

    @Test
    void testUpdateFlightReturnsUpdatedFlight() {
        when(flightService.updateFlight(eq(1L), any())).thenReturn(flight);

        ResponseEntity<?> response = controller.updateFlight(1L, flight);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(flight, response.getBody());
        verify(flightService).updateFlight(1L, flight);
    }

    @Test
    void testDeleteFlightReturnsSuccessMessage() {
        when(flightService.deleteFlight(1L)).thenReturn("Flight deleted successfully.");

        ResponseEntity<String> response = controller.deleteFlight(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Flight deleted successfully.", response.getBody());
        verify(flightService).deleteFlight(1L);
    }

    @Test
    void testSearchFlightsReturnsResult() {
        LocalDate date = LocalDate.of(2025, 6, 25);
        when(flightService.searchFlights("Delhi", "Mumbai", date)).thenReturn(List.of(flight));

        ResponseEntity<List<Flight>> response = controller.searchFlights("Delhi", "Mumbai", date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }
  @Test
    void testCircuitBreakerFallbackReturnsEmptyList() {
        ResponseEntity<List<Booking>> fallback = controller.getBooking(new RuntimeException("Feign down"));
        assertEquals(HttpStatus.OK, fallback.getStatusCode());
        assertTrue(fallback.getBody().isEmpty());
    }
}
