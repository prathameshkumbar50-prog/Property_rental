package com.propertyrental.system.repository;

import com.propertyrental.system.entity.RentalUnit;
import com.propertyrental.system.entity.UnitStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalUnitRepository extends JpaRepository<RentalUnit, Long> {

    boolean existsByPropertyPropertyId(Long propertyId);

    long countByPropertyPropertyId(Long propertyId);

    long countByUnitStatus(UnitStatus unitStatus);

    boolean existsByPropertyPropertyIdAndUnitNumberIgnoreCase(Long propertyId, String unitNumber);

    boolean existsByPropertyPropertyIdAndUnitNumberIgnoreCaseAndUnitIdNot(Long propertyId, String unitNumber, Long unitId);

    List<RentalUnit> findByPropertyPropertyIdOrderByUnitNumberAsc(Long propertyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM RentalUnit u JOIN FETCH u.property WHERE u.unitId = :unitId")
    Optional<RentalUnit> findByIdForUpdate(@Param("unitId") Long unitId);

    @Query("""
        SELECT u FROM RentalUnit u
        JOIN FETCH u.property p
        WHERE (:propertyId IS NULL OR p.propertyId = :propertyId)
          AND (:status IS NULL OR u.unitStatus = :status)
          AND (:search IS NULL OR :search = ''
               OR LOWER(u.unitNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.propertyCode) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY p.propertyName ASC, u.unitNumber ASC
    """)
    List<RentalUnit> searchUnits(@Param("propertyId") Long propertyId,
                                 @Param("status") UnitStatus status,
                                 @Param("search") String search);
}
