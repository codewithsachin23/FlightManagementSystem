package com.flightbookingsystem.adminservice.controller;

import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import com.flightbookingsystem.adminservice.service.SeatManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SeatManagementControllerTest {

    @InjectMocks
    private SeatManagementController controller;

    @Mock
    private SeatManagementService seatService;

    private Seat seat;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        Flight flight = new Flight();
        flight.setId(1L);

        seat = Seat.builder()
                .id(101L)
                .seatNumber("12A")
                .status(SeatStatus.AVAILABLE)
                .price(4200.0)
                .flight(flight)
                .build();
    }

    @Test
    void testGetSeatsByFlight() {
        when(seatService.getSeatsByFlight(1L)).thenReturn(List.of(seat));

        ResponseEntity<List<Seat>> response = controller.getSeatsByFlight(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("12A", response.getBody().get(0).getSeatNumber());
        verify(seatService).getSeatsByFlight(1L);
    }

    @Test
    void testGetAvailableSeats() {
        when(seatService.getAvailableSeats(1L)).thenReturn(List.of(seat));

        ResponseEntity<List<Seat>> response = controller.getAvailableSeats(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals(SeatStatus.AVAILABLE, response.getBody().get(0).getStatus());
        verify(seatService).getAvailableSeats(1L);
    }

    @Test
    void testBookSeat() {
        when(seatService.bookSeat(101L)).thenReturn("Seat booked successfully");

        ResponseEntity<String> response = controller.bookSeat(101L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Seat booked successfully", response.getBody());
        verify(seatService).bookSeat(101L);
    }

    @Test
    void testCancelBooking() {
        when(seatService.cancelBooking(1L, 101L)).thenReturn("Booking cancelled");

        ResponseEntity<String> response = controller.cancelBooking(1L, 101L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking cancelled", response.getBody());
        verify(seatService).cancelBooking(1L, 101L);
    }

    @Test
    void testGetSeatDetails() {
        when(seatService.getSeatDetails(101L)).thenReturn(seat);

        ResponseEntity<Seat> response = controller.getSeatDetails(101L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("12A", response.getBody().getSeatNumber());
        verify(seatService).getSeatDetails(101L);
    }
}