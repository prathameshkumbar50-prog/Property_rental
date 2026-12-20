package com.propertyrental.system.repository;

import com.propertyrental.system.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    boolean existsByPropertyCodeIgnoreCase(String propertyCode);

    boolean existsByPropertyCodeIgnoreCaseAndPropertyIdNot(String propertyCode, Long propertyId);

    Optional<Property> findByPropertyCodeIgnoreCase(String propertyCode);

    long countByActiveTrue();

    @Query("""
        SELECT p FROM Property p
        WHERE (:active IS NULL OR p.active = :active)
          AND (:search IS NULL OR :search = ''
               OR LOWER(p.propertyCode) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.propertyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.managerName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.address) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY p.propertyId DESC
    """)
    List<Property> searchProperties(@Param("search") String search, @Param("active") Boolean active);
}
