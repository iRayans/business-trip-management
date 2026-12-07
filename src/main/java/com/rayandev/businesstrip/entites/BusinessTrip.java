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

    @Column(name = "destination", nullable = false, length = 255)
    private String destination;

    @Column(name = "type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private BusinessTripTypeEnum type;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private BusinessTripStatusEnum status = BusinessTripStatusEnum.SCHEDULED;

    @Column(name = "purpose", nullable = false, columnDefinition = "TEXT")
    private String purpose;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


}
