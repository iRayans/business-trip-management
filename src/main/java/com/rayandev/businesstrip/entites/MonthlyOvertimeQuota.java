package com.rayandev.businesstrip.entites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "monthly_overtime_quotas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyOvertimeQuota {

    @Id
    @Column(name = "overtime_month")
    private LocalDate overtimeMonth;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quota_year", nullable = false)
    private AnnualOvertimeQuota annualOvertimeQuota;

    @Column(name = "allocated_seats", nullable = false)
    private Integer allocatedSeats;
}