package com.flightbookingsystem.bookingservice.service;

import com.flightbookingsystem.bookingservice.feign.AdminServiceClient;
import com.flightbookingsystem.bookingservice.feign.PaymentClient;
import com.flightbookingsystem.bookingservice.model.*;
import com.flightbookingsystem.bookingservice.repository.BookingRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingManagementServiceTest {

    @InjectMocks
    private BookingManagementService service;

    @Mock
    private AdminServiceClient adminServiceClient;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PaymentClient paymentClient;

    @Mock
    private HttpServletRequest mockRequest;

    private Seat seat;
    private BookingRequest bookingRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        seat = new Seat(1L, 101L, "12A", "AVAILABLE", 4500.0);
        bookingRequest = new BookingRequest("suraj", 30, "Male");

        // Mock the Authorization header
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer test-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));
    }

    @Test
    void createBooking_ShouldSucceedWithValidInput() {
        when(adminServiceClient.getAvailableSeats(101L)).thenReturn(List.of(seat));
        when(bookingRepository.findByReferenceId(any())).thenReturn(null);
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArguments()[0]);

        PaymentResponse mockResponse = new PaymentResponse("SUCCESS", "Payment started", "sess123", "https://link");
        when(paymentClient.checkout(any())).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<List<PaymentResponse>> result = service.createBooking(101L, List.of(bookingRequest));

        assertEquals(1, result.getBody().size());
        assertEquals("SUCCESS", result.getBody().get(0).getStatus());
        verify(adminServiceClient).bookSeat(seat.getId(), "Bearer test-token");
    }

    @Test
    void cancelBooking_ShouldMarkCancelled() {
        Booking booking = new Booking();
        booking.setFlightId(101L);
        booking.setSeatId(1L);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByReferenceId(111L)).thenReturn(booking);
        when(bookingRepository.save(any())).thenReturn(booking);

        String result = service.CancelBooking(111L);

        assertEquals("Booking Canceled", result.getBytes());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }


    @Test
    void searchBooking_ShouldReturnBookingByRefId() {
        Booking booking = new Booking();
        booking.setReferenceId(222L);

        when(bookingRepository.findByReferenceId(222L)).thenReturn(booking);

        ResponseEntity<Booking> result = service.searchBooking(222L);

        assertEquals(222L, result.getBody().getReferenceId());
    }

}