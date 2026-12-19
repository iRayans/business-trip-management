package com.rayandev.businesstrip.excpetions;

public class PdfGenerationException extends RuntimeException {
    public PdfGenerationException(String message, Exception e) {
        super(message);
    }
}
