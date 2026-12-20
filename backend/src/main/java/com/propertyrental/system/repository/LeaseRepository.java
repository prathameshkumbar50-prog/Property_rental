package com.propertyrental.system.repository;

import com.propertyrental.system.entity.Lease;
import com.propertyrental.system.entity.LeaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaseRepository extends JpaRepository<Lease, Long> {

    boolean existsByTenantTenantId(Long tenantId);

    long countByTenantTenantId(Long tenantId);

    boolean existsByRentalUnitUnitId(Long unitId);

    boolean existsByRentalUnitUnitIdAndLeaseStatus(Long unitId, LeaseStatus leaseStatus);

    boolean existsByRentalUnitPropertyPropertyIdAndLeaseStatus(Long propertyId, LeaseStatus leaseStatus);

    long countByLeaseStatus(LeaseStatus leaseStatus);

    @Query("""
        SELECT l FROM Lease l
        WHERE l.rentalUnit.unitId = :unitId
          AND l.leaseStatus = com.propertyrental.system.entity.LeaseStatus.ACTIVE
          AND (:excludeLeaseId IS NULL OR l.leaseId <> :excludeLeaseId)
          AND l.startDate <= :endDate
          AND l.endDate >= :startDate
        ORDER BY l.startDate ASC
    """)
    List<Lease> findOverlappingActiveLeases(@Param("unitId") Long unitId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate,
                                            @Param("excludeLeaseId") Long excludeLeaseId);

    @Query("""
        SELECT l FROM Lease l
        JOIN FETCH l.tenant t
        JOIN FETCH l.rentalUnit u
        JOIN FETCH u.property p
        WHERE (:status IS NULL OR l.leaseStatus = :status)
          AND (:unitId IS NULL OR u.unitId = :unitId)
          AND (:tenantId IS NULL OR t.tenantId = :tenantId)
          AND (:expiringBefore IS NULL OR (l.leaseStatus = com.propertyrental.system.entity.LeaseStatus.ACTIVE
               AND l.endDate >= :today AND l.endDate <= :expiringBefore))
        ORDER BY l.leaseId DESC
    """)
    List<Lease> searchLeases(@Param("status") LeaseStatus status,
                             @Param("unitId") Long unitId,
                             @Param("tenantId") Long tenantId,
                             @Param("today") LocalDate today,
                             @Param("expiringBefore") LocalDate expiringBefore);

    @Query("""
        SELECT l FROM Lease l
        JOIN FETCH l.tenant t
        JOIN FETCH l.rentalUnit u
        JOIN FETCH u.property p
        WHERE l.leaseStatus = com.propertyrental.system.entity.LeaseStatus.ACTIVE
          AND l.endDate >= :today
          AND l.endDate <= :endDateLimit
        ORDER BY l.endDate ASC
    """)
    List<Lease> findExpiringActiveLeases(@Param("today") LocalDate today,
                                         @Param("endDateLimit") LocalDate endDateLimit);

    @Query("""
        SELECT l FROM Lease l
        JOIN FETCH l.tenant t
        JOIN FETCH l.rentalUnit u
        JOIN FETCH u.property p
        WHERE t.tenantId = :tenantId
        ORDER BY l.startDate DESC
    """)
    List<Lease> findByTenantIdWithDetails(@Param("tenantId") Long tenantId);

    @Query("""
        SELECT l FROM Lease l
        JOIN FETCH l.tenant t
        JOIN FETCH l.rentalUnit u
        JOIN FETCH u.property p
        WHERE u.unitId = :unitId
          AND l.leaseStatus = com.propertyrental.system.entity.LeaseStatus.ACTIVE
        ORDER BY l.startDate ASC
    """)
    List<Lease> findActiveByUnitIdWithDetails(@Param("unitId") Long unitId);
}
