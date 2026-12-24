package com.rayandev.businesstrip.excpetions;

public class QuotaException extends RuntimeException {

    public QuotaException(String message) {
        super(message);
    }
}
