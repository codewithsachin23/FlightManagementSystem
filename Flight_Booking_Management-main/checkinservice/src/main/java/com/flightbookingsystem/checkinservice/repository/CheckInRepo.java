package com.flightbookingsystem.checkinservice.repository;
import com.flightbookingsystem.checkinservice.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckInRepo extends JpaRepository<CheckIn,Long> {
    Optional<CheckIn> findByReferenceId(Long referenceId);
    List<CheckIn> findByUserEmail(String userEmail);
}
