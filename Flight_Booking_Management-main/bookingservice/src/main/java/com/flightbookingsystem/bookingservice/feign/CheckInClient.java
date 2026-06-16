package com.flightbookingsystem.bookingservice.feign;

import com.flightbookingsystem.bookingservice.model.CheckIn;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name="CheckInService")
public interface CheckInClient {
    @GetMapping("/check/getByReferenceID/{referenceID}")
    ResponseEntity<CheckIn> getByReferenceID(@PathVariable Long referenceID,@RequestHeader("Authorization") String token);
}
