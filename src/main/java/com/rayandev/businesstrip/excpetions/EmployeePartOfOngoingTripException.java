package com.rayandev.businesstrip.excpetions;

public class EmployeePartOfOngoingTripException extends RuntimeException {
    public EmployeePartOfOngoingTripException(String message) {
        super(message);
    }
}
