package com.flightbookingsystem.bookingservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private String name;
    private int age;
    private String gender;
    private Long flightID;
    private String SeatNumber;
    private Long referenceId;
}
