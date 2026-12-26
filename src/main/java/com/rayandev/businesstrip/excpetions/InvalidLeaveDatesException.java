package com.rayandev.businesstrip.excpetions;

public class InvalidLeaveDatesException extends RuntimeException {
    public InvalidLeaveDatesException(String message) {
        super(message);
    }
}
