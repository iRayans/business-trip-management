package com.rayandev.businesstrip.excpetions;

public class EmployeeNotActiveException extends RuntimeException {
    public EmployeeNotActiveException(String message) {
        super(message);
    }
}
