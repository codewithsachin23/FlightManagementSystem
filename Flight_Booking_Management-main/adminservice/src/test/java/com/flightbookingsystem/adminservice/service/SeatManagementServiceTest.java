package com.flightbookingsystem.adminservice.service;

import com.flightbookingsystem.adminservice.exception.SeatNotFoundException;
import com.flightbookingsystem.adminservice.model.Flight;
import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import com.flightbookingsystem.adminservice.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SeatManagementServiceTest {

    @InjectMocks
    private SeatManagementService seatService;

    @Mock
    private SeatRepository seatRepository;

    private Seat availableSeat;
    private Seat bookedSeat;
    private Flight flight;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        flight = new Flight();
        flight.setId(1L);

        availableSeat = Seat.builder()
                .id(101L)
                .seatNumber("12A")
                .status(SeatStatus.AVAILABLE)
                .price(4500.0)
                .flight(flight)
                .build();

        bookedSeat = Seat.builder()
                .id(102L)
                .seatNumber("12B")
                .status(SeatStatus.BOOKED)
                .price(4500.0)
                .flight(flight)
                .build();
    }

    @Test
    void testGetSeatsByFlight() {
        when(seatRepository.findByFlightId(1L)).thenReturn(List.of(availableSeat, bookedSeat));

        List<Seat> seats = seatService.getSeatsByFlight(1L);

        assertEquals(2, seats.size());
        verify(seatRepository).findByFlightId(1L);
    }

    @Test
    void testGetAvailableSeats() {
        when(seatRepository.findByFlightIdAndStatus(1L, SeatStatus.AVAILABLE)).thenReturn(List.of(availableSeat));

        List<Seat> result = seatService.getAvailableSeats(1L);

        assertEquals(1, result.size());
        assertEquals(SeatStatus.AVAILABLE, result.get(0).getStatus());
        verify(seatRepository).findByFlightIdAndStatus(1L, SeatStatus.AVAILABLE);
    }

    @Test
    void testBookSeat_Success() throws SeatNotFoundException {
        when(seatRepository.findById(101L)).thenReturn(Optional.of(availableSeat));
        when(seatRepository.save(any())).thenReturn(availableSeat);

        String result = seatService.bookSeat(101L);

        assertEquals("Seat booked successfully.", result);
        assertEquals(SeatStatus.BOOKED, availableSeat.getStatus());
    }

    @Test
    void testBookSeat_AlreadyBooked() throws SeatNotFoundException {
        when(seatRepository.findById(102L)).thenReturn(Optional.of(bookedSeat));

        String result = seatService.bookSeat(102L);

        assertEquals("Seat is already booked.", result);
        assertEquals(SeatStatus.BOOKED, bookedSeat.getStatus());
    }

    @Test
    void testBookSeat_ThrowsExceptionWhenSeatNotFound() {
        when(seatRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(SeatNotFoundException.class, () -> seatService.bookSeat(999L));
    }

    @Test
    void testGetSeatDetails_Success() throws SeatNotFoundException {
        when(seatRepository.findById(101L)).thenReturn(Optional.of(availableSeat));

        Seat result = seatService.getSeatDetails(101L);

        assertNotNull(result);
        assertEquals("12A", result.getSeatNumber());
    }

    @Test
    void testGetSeatDetails_NotFound() {
        when(seatRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(SeatNotFoundException.class, () -> seatService.getSeatDetails(999L));
    }

    @Test
    void testCancelBooking_Success() {
        when(seatRepository.findByFlightId(1L)).thenReturn(List.of(availableSeat, bookedSeat));

        String result = seatService.cancelBooking(1L, 102L);

        assertEquals("Seat cancelled successfully.", result);
        verify(seatRepository).save(bookedSeat);
    }

    @Test
    void testCancelBooking_SeatNotFound() {
        when(seatRepository.findByFlightId(1L)).thenReturn(List.of(availableSeat, bookedSeat));

        String result = seatService.cancelBooking(1L, 999L);

        assertEquals("Seat not Found", result);
        verify(seatRepository, never()).save(any());
    }
}