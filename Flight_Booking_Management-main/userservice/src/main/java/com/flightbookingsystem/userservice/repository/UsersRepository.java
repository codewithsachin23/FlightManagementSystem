package com.flightbookingsystem.userservice.repository;

import com.flightbookingsystem.userservice.model.Roles;
import com.flightbookingsystem.userservice.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users,Long> {
    boolean existsByEmail(String email);
    Optional<Users> findByEmail(String email);
    long countByRole(Roles role);
}
