package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.MonthlyOvertimeQuota;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonthlyOvertimeQuotaRepository extends JpaRepository<MonthlyOvertimeQuota, LocalDate> {
    List<MonthlyOvertimeQuota> findByAnnualOvertimeQuota_QuotaYearOrderByOvertimeMonthAsc(Integer year);
}
