package com.flightbookingsystem.paymentsgateway.controller;

import com.flightbookingsystem.paymentsgateway.model.PaymentRequest;
import com.flightbookingsystem.paymentsgateway.model.PaymentResponse;
import com.flightbookingsystem.paymentsgateway.services.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
@Slf4j
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/pay")
    public ResponseEntity<PaymentResponse> checkout(@RequestBody PaymentRequest paymentRequest) {
        log.info("Initiating payment for request: {}", paymentRequest);
        PaymentResponse paymentResponse = paymentService.checkoutPayment(paymentRequest);
        log.info("Payment processed successfully. Transaction ID: {}", paymentResponse.getStatus());
        return ResponseEntity.status(HttpStatus.OK).body(paymentResponse);
    }
}