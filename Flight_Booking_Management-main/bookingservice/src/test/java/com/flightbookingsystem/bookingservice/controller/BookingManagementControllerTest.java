package com.flightbookingsystem.bookingservice.controller;

import com.flightbookingsystem.bookingservice.model.*;
import com.flightbookingsystem.bookingservice.service.BookingManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingManagementControllerTest {

    @InjectMocks
    private BookingManagementController controller;

    @Mock
    private BookingManagementService service;

    private Booking booking;
    private PaymentResponse paymentResponse;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        booking = new Booking();
        booking.setId(1L);
        booking.setFlightId(101L);
        booking.setPassengerName("suraj");
        booking.setAge(32);
        booking.setGender("Male");
        booking.setSeatId(201L);
        booking.setSeatNumber("14C");
        booking.setPrice(4700.0);
        booking.setReferenceId(5555555555L);
        booking.setStatus(BookingStatus.CONFIRMED);

        paymentResponse = new PaymentResponse();
        paymentResponse.setStatus("SUCCESS");
        paymentResponse.setMessage("Booking confirmed");
        paymentResponse.setSessionId("sess_abc123");
        paymentResponse.setSessionUrl("https://payment.example.com/session/abc123");
    }



    @Test
    void searchBooking_shouldReturnSingleBooking() {
        when(service.searchBooking(5555555555L)).thenReturn(ResponseEntity.ok(booking));

        ResponseEntity<Booking> response = controller.searchBooking(5555555555L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("14C", response.getBody().getSeatNumber());
        assertEquals(BookingStatus.CONFIRMED, response.getBody().getStatus());
    }

    @Test
    void bookSeats_shouldReturnPaymentResponse() {
        List<BookingRequest> requests = List.of(new BookingRequest());

        when(service.createBooking(101L, requests)).thenReturn(ResponseEntity.ok(List.of(paymentResponse)));

        ResponseEntity<List<PaymentResponse>> response = controller.bookSeats(101L, requests);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());

        PaymentResponse result = response.getBody().get(0);
        assertEquals("SUCCESS", result.getStatus());
        assertEquals("Booking confirmed", result.getMessage());
        assertEquals("sess_abc123", result.getSessionId());
        assertEquals("https://payment.example.com/session/abc123", result.getSessionUrl());

        verify(service).createBooking(101L, requests);
    }

    @Test
    void cancelBooking_shouldReturnSuccessMessage() {
        when(service.CancelBooking(5555555555L)).thenReturn(String.valueOf(ResponseEntity.ok("Booking cancelled")));

        ResponseEntity<String> response = controller.CancelBooking(5555555555L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking cancelled", response.getBody());
    }

    @Test
    void cancelSeat_fallbackShouldReturnErrorMessage() {
        ResponseEntity<String> response = controller.cancelSeat(5555555555L, new RuntimeException());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking cancellation failed. Please try again later", response.getBody());
    }

    @Test
    void getAllSeats_fallbackShouldReturnEmptyList() {
        ResponseEntity<List<PaymentResponse>> response = controller.getAllSeats(101L, List.of(), new Exception());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

   }