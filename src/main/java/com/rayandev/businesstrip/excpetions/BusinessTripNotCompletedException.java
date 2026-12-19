package com.rayandev.businesstrip.excpetions;

public class BusinessTripNotCompletedException extends RuntimeException {
    public BusinessTripNotCompletedException(String message) {
        super(message);
    }
}
