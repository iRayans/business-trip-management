package com.rayandev.businesstrip.excpetions;

public class InvalidTripDateException extends RuntimeException {
    public InvalidTripDateException(String message) {
        super(message);
    }
}
