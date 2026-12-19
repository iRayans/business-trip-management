package com.rayandev.businesstrip.excpetions;

import java.util.List;

public class OvertimeConflictException extends RuntimeException {
    private final List<Integer> months;

    public OvertimeConflictException(List<Integer> months) {
        super("Duplicate overtime months: " + months);
        this.months = List.copyOf(months);
    }

    public List<Integer> getMonths() {
        return months;
    }
}
