package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.BusinessTrip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BusinessTripRepository extends JpaRepository<BusinessTrip, UUID> {
}
