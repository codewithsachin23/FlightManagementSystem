package com.flightbookingsystem.bookingservice.repository;

import com.flightbookingsystem.bookingservice.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Booking findByReferenceId(Long referenceId);
    List<Booking> findByFlightId(Long flightId);

    List<Booking> findByUserEmail(String userEmail);
}
