package com.rayandev.businesstrip.entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "annual_overtime_quotas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnnualOvertimeQuota {

    @Id
    @Column(name = "quota_year")
    private Integer quotaYear;

    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;
}