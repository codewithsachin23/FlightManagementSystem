package com.flightbookingsystem.checkinservice.exception;

public class CheckInAlreadyDoneException extends RuntimeException{
    public CheckInAlreadyDoneException(String message){
        super(message);
    }
}
