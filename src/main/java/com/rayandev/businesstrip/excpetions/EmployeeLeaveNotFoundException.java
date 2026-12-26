package com.rayandev.businesstrip.excpetions;

public class EmployeeLeaveNotFoundException extends RuntimeException {
    public EmployeeLeaveNotFoundException(String message) {
        super(message);
    }
}
