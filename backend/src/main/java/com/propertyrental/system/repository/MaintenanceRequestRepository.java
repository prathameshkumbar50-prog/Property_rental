package com.propertyrental.system.repository;

import com.propertyrental.system.entity.MaintenancePriority;
import com.propertyrental.system.entity.MaintenanceRequest;
import com.propertyrental.system.entity.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    boolean existsByRentalUnitUnitId(Long unitId);

    boolean existsByTenantTenantId(Long tenantId);

    long countByStatus(MaintenanceStatus status);

    @Query("""
        SELECT m FROM MaintenanceRequest m
        JOIN FETCH m.rentalUnit u
        JOIN FETCH u.property p
        JOIN FETCH m.tenant t
        WHERE (:status IS NULL OR m.status = :status)
          AND (:priority IS NULL OR m.priority = :priority)
          AND (:unitId IS NULL OR u.unitId = :unitId)
          AND (:tenantId IS NULL OR t.tenantId = :tenantId)
        ORDER BY m.requestDate DESC, m.requestId DESC
    """)
    List<MaintenanceRequest> searchRequests(@Param("status") MaintenanceStatus status,
                                            @Param("priority") MaintenancePriority priority,
                                            @Param("unitId") Long unitId,
                                            @Param("tenantId") Long tenantId);

    @Query("""
        SELECT m FROM MaintenanceRequest m
        JOIN FETCH m.rentalUnit u
        JOIN FETCH u.property p
        JOIN FETCH m.tenant t
        ORDER BY m.requestDate DESC, m.requestId DESC
    """)
    List<MaintenanceRequest> findAllWithDetails();
}
