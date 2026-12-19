package com.rayandev.businesstrip.services;

import java.util.UUID;

public interface BusinessTripPdfExportService {
    byte[] exportBusinessTrip(UUID tripId);
}
