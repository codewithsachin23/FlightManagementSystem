package com.flightbookingsystem.bookingservice.service;

import com.flightbookingsystem.bookingservice.feign.AdminServiceClient;
import com.flightbookingsystem.bookingservice.feign.CheckInClient;
import com.flightbookingsystem.bookingservice.feign.PaymentClient;
import com.flightbookingsystem.bookingservice.model.*;
import com.flightbookingsystem.bookingservice.producer.RabbitMqProducer;
import com.flightbookingsystem.bookingservice.repository.BookingRepository;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class BookingManagementService {

    @Autowired
    private AdminServiceClient adminServiceClient;

    @Autowired
    private RabbitMqProducer rabbitMqProducer;


    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private CheckInClient checkInClient;

    private Long generateReferenceId() {
        Long refId;
        do {
            refId = 100000L + (long)(Math.random() * 900000);
        } while (bookingRepository.findByReferenceId(refId) != null);
        return refId;
    }

    Flight flight = new Flight();
    String email;

    public ResponseEntity<List<PaymentResponse>> createBooking(Long flightId, List<BookingRequest> bookingRequests) {
        log.info("Initiating booking for flight ID: {} with {} request(s)", flightId, bookingRequests.size());
        String token = extractFromRequest();
        String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
        List<Seat> availableSeats = adminServiceClient.getAvailableSeats(flightId);
        email = getCurrentUsername();

        if (availableSeats.size() < bookingRequests.size()) {
            log.warn("Insufficient available seats for flight ID: {}", flightId);
            throw new RuntimeException("Not enough available seats");
        }

        List<BookingResponse> bookingResponses = new ArrayList<>();
        List<Long> reffID = new ArrayList<>();
        List<Booking> bookings = new ArrayList<>();
        double totalAmount = 0;
        flight = adminServiceClient.getFlightDetails(flightId).getBody();

        for (int i = 0; i < bookingRequests.size(); i++) {
            BookingRequest p = bookingRequests.get(i);
            Seat seat = availableSeats.get(i);
            adminServiceClient.bookSeat(seat.getId(), authHeader);
            totalAmount += seat.getPrice();
            Booking booking = new Booking();
            booking.setFlightId(flightId);
            booking.setFlightName(flight.getAirline());
            booking.setDeparture(flight.getDeparture());
            booking.setDestination(flight.getDestination());
            booking.setPassengerName(p.getName());
            booking.setAge(p.getAge());
            booking.setGender(p.getGender());
            booking.setUserEmail(email);
            booking.setBookingDateTime(LocalDateTime.now());
            booking.setSeatId(seat.getId());
            booking.setSeatNumber(seat.getSeatNumber());
            booking.setPrice(seat.getPrice());
            booking.setStatus(BookingStatus.PENDING);
            Long refId = generateReferenceId();
            booking.setReferenceId(refId);
            booking.setCheckInStatus(CheckInStatus.NOT_CHECKED_IN);
            reffID.add(booking.getReferenceId());

            bookingResponses.add(new BookingResponse(booking.getPassengerName(), booking.getAge(), booking.getGender(),
                    booking.getFlightId(), booking.getSeatNumber(), refId));
            bookings.add(bookingRepository.save(booking));
        }

        PaymentRequest paymentRequest = new PaymentRequest(totalAmount, (long) bookingResponses.size(),
                "Flight Tickets", "INR", flightId, reffID);

        PaymentResponse paymentResponse = paymentClient.checkout(paymentRequest).getBody();
        log.info("Booking completed. Payment initiated for flight ID: {} - Total amount: {}", flightId, totalAmount);
        return ResponseEntity.ok(Collections.singletonList(paymentResponse));
    }

    public String CancelBooking(Long referenceID) {
        log.info("Cancellation request received for reference ID: {}", referenceID);
        String token = extractFromRequest();
        String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
        Booking booking = bookingRepository.findByReferenceId(referenceID);

        if (booking == null) {
            log.warn("Booking not found for reference ID: {}", referenceID);
            return "Booking not found";
        }

        if (booking.getStatus().equals(BookingStatus.CANCELLED)) {
            log.info("Booking already canceled for reference ID: {}", referenceID);
            return "Booking already Canceled for this reference ID: " + referenceID + " Thank you";
        }

        CheckIn checkIn=checkInClient.getByReferenceID(referenceID,authHeader).getBody();
        if (checkIn!=null&&checkIn.getCheckInStatus().equals(CheckInStatus.CHECKED_IN)){
            System.out.println("checkin data parasent");
            log.warn("CheckIn Done for reference ID: {}", referenceID);
            return "Check-In Done for Reference id now it not be cancel";
        }

        adminServiceClient.cancelBooking(booking.getFlightId(), booking.getSeatId(), authHeader);
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        log.info("Booking canceled for reference ID: {}", referenceID);
        return "Booking Canceled";
    }

    public List<Booking> viewAllBooking(Long flightId) {
        log.info("Fetching all bookings for flight ID: {}", flightId);
        return bookingRepository.findByFlightId(flightId);
    }

    public ResponseEntity<Booking> searchBooking(Long referenceID) {
        log.info("Searching booking by reference ID: {}", referenceID);
        return ResponseEntity.ok(bookingRepository.findByReferenceId(referenceID));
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
        log.error("Authorization header not found in request");
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization header not found");
    }

    public List<EmailRequest> success(List<Long> referenceIds) {
        log.info("Processing successful payment confirmation for reference IDs: {}", referenceIds);
        List<EmailRequest> details = new ArrayList<>();

        for (Long refId : referenceIds) {
            Booking booking = bookingRepository.findByReferenceId(refId);
            if (booking != null && booking.getStatus().equals(BookingStatus.PENDING)) {
                booking.setStatus(BookingStatus.CONFIRMED);
                Booking b = bookingRepository.save(booking);

                EmailRequest em = new EmailRequest();
                em.setFlightName(flight.getAirline());
                em.setRecipientEmail(email);
                em.setPassengerName(b.getPassengerName());
                em.setBookingId(String.valueOf(b.getReferenceId()));
                em.setFlightId(String.valueOf(b.getFlightId()));
                em.setDepartureAirport(flight.getDeparture());
                em.setArrivalAirport(flight.getDestination());
                em.setDepartureTime(flight.getArrivalTime());
                em.setArrivalTime(flight.getDepartureTime());
                em.setSeatNumber(b.getSeatNumber());
                em.setTotalAmountPaid(b.getPrice());
                em.setStatus(String.valueOf(b.getStatus()));
                details.add(em);
            }
        }
        rabbitMqProducer.sendBookingDetail(details);
        log.info("Email notifications sent for confirmed bookings.");
        return details;
    }

    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }

    public List<Booking> getBookingByUser(String userEmail) {
        List<Booking> li=bookingRepository.findByUserEmail(userEmail);
        if(li.isEmpty()){
            log.info("No booking found");
            return Collections.emptyList();
        }else{
            log.info("Booking for user: {} found successfully",userEmail);
            return li;
        }
    }

    public String updateCheckInStatus(Long referenceID) {
        Booking booking=bookingRepository.findByReferenceId(referenceID);
        if(booking==null||booking.getCheckInStatus().equals(CheckInStatus.CHECKED_IN)){
            log.info("Booking for reference id {} not available for check In",referenceID);
            return "not available for check In";
        }
        booking.setCheckInStatus(CheckInStatus.CHECKED_IN);
        bookingRepository.save(booking);
        return "Check In status updated successfully";
    }
}