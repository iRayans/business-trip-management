package com.rayandev.businesstrip.excpetions;

public class InvalidTripStatusException extends RuntimeException {
    public InvalidTripStatusException(String message) {
        super(message);
    }
}
