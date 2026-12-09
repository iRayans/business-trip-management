package com.rayandev.businesstrip.entites;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.util.UUID;

@Embeddable
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeBusinessTripId {

    @Column
    private UUID employeeId;
    @Column
    private UUID businessTripId;
}
