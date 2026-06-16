package com.flightbookingsystem.paymentsgateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
    private double amount;
    private Long quantity;
    private String name;
    private String currency;
    private Long flightId;
    private List<Long> referenceId;

}
