package com.flightbookingsystem.checkinservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckInRequest {
        private Long referenceID;
        private Long flightId;
        private Long seatId;
        private String seatNumber;
        private String passengerName;
        private int age;
        private String gender;
}
