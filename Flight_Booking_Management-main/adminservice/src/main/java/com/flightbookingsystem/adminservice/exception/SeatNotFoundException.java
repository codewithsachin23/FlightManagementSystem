package com.flightbookingsystem.adminservice.exception;

public class SeatNotFoundException  extends RuntimeException{
    public SeatNotFoundException(String message) {
        super(message);
    }
}
