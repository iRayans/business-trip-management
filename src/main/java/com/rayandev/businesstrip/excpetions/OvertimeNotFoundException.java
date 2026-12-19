package com.rayandev.businesstrip.excpetions;

public class OvertimeNotFoundException extends RuntimeException {
    public OvertimeNotFoundException(String message) {
        super(message);
    }
}
