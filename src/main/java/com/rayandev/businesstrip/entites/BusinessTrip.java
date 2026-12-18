package com.rayandev.businesstrip.entites;

import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "business_trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessTrip {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "decision_number", nullable = false, unique = true, length = 50)
    private String decisionNumber;

    @Column(name = "destination", nullable = false, length = 255)
    private String destination;

    @Column(name = "type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private BusinessTripTypeEnum type;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private BusinessTripStatusEnum status;

    @Column(name = "purpose", columnDefinition = "TEXT")
    private String purpose;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "actual_start_date")
    private LocalDate actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;


    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


}
