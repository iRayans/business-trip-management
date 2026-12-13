package com.rayandev.businesstrip.excpetions;

public class TripAssignmentAlreadyExistsException extends RuntimeException {
    public TripAssignmentAlreadyExistsException(String message) {
        super(message);
    }
}
