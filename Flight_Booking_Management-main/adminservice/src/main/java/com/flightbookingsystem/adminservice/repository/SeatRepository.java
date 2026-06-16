package com.flightbookingsystem.adminservice.repository;

import com.flightbookingsystem.adminservice.model.Seat;
import com.flightbookingsystem.adminservice.model.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SeatRepository extends JpaRepository<Seat,Long> {
    List<Seat> findByFlightId(Long flightId);
    List<Seat> findByFlightIdAndStatus(Long flightId, SeatStatus seatStatus);
}
