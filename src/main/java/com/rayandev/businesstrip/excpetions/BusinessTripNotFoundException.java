package com.rayandev.businesstrip.excpetions;

public class BusinessTripNotFoundException extends RuntimeException {
    public BusinessTripNotFoundException(String message) {
        super(message);
    }
}
