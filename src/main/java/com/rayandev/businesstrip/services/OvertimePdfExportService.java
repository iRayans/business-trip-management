package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeFilterDto;

public interface OvertimePdfExportService {
    byte[] export(OvertimeFilterDto filter);
}
