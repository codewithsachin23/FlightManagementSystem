package com.flightbookingsystem.bookingservice.feign;

import com.flightbookingsystem.bookingservice.model.PaymentRequest;
import com.flightbookingsystem.bookingservice.model.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payments-gateway")
public interface PaymentClient {
    @PostMapping("/payment/pay")
    public ResponseEntity<PaymentResponse> checkout(@RequestBody PaymentRequest paymentRequest);
}
