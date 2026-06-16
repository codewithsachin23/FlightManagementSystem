package com.flightbookingsystem.paymentsgateway.repository;

import com.flightbookingsystem.paymentsgateway.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepo extends JpaRepository<Payment,Long> {

}
