package com.flightbookingsystem.bookingservice.feign;

import com.flightbookingsystem.bookingservice.model.ValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "userservice")
public interface AuthClient {
    @GetMapping("/validate")
    ResponseEntity<ValidationResponse> validate(@RequestHeader("Authorization") String token);
}
