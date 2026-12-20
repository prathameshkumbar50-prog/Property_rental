package com.propertyrental.system.service;

import com.propertyrental.system.dto.PropertyRequest;
import com.propertyrental.system.dto.PropertyResponse;
import com.propertyrental.system.entity.LeaseStatus;
import com.propertyrental.system.entity.Property;
import com.propertyrental.system.exception.ConflictException;
import com.propertyrental.system.exception.ResourceNotFoundException;
import com.propertyrental.system.repository.LeaseRepository;
import com.propertyrental.system.repository.PropertyRepository;
import com.propertyrental.system.repository.RentalUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final RentalUnitRepository rentalUnitRepository;
    private final LeaseRepository leaseRepository;

    public PropertyService(PropertyRepository propertyRepository,
                           RentalUnitRepository rentalUnitRepository,
                           LeaseRepository leaseRepository) {
        this.propertyRepository = propertyRepository;
        this.rentalUnitRepository = rentalUnitRepository;
        this.leaseRepository = leaseRepository;
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> getAllProperties(String search, Boolean active) {
        String normalized = search != null ? search.trim() : null;
        return propertyRepository.searchProperties(normalized, active).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getPropertyById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public PropertyResponse createProperty(PropertyRequest request) {
        String code = request.getPropertyCode().trim().toUpperCase();
        if (propertyRepository.existsByPropertyCodeIgnoreCase(code)) {
            throw new ConflictException("A property with code '" + code + "' already exists.");
        }

        Property property = new Property(
                code,
                request.getPropertyName().trim(),
                request.getPropertyType(),
                request.getAddress().trim(),
                request.getCity().trim(),
                request.getManagerName().trim(),
                request.getActive() != null ? request.getActive() : Boolean.TRUE
        );
        return toResponse(propertyRepository.save(property));
    }

    @Transactional
    public PropertyResponse updateProperty(Long id, PropertyRequest request) {
        Property property = findEntityById(id);
        String code = request.getPropertyCode().trim().toUpperCase();

        if (propertyRepository.existsByPropertyCodeIgnoreCaseAndPropertyIdNot(code, id)) {
            throw new ConflictException("Another property with code '" + code + "' already exists.");
        }

        boolean newActive = request.getActive() != null ? request.getActive() : property.getActive();
        if (!newActive && leaseRepository.existsByRentalUnitPropertyPropertyIdAndLeaseStatus(id, LeaseStatus.ACTIVE)) {
            throw new ConflictException("Cannot deactivate property '" + property.getPropertyName()
                    + "' while one or more rental units have active leases.");
        }

        property.setPropertyCode(code);
        property.setPropertyName(request.getPropertyName().trim());
        property.setPropertyType(request.getPropertyType());
        property.setAddress(request.getAddress().trim());
        property.setCity(request.getCity().trim());
        property.setManagerName(request.getManagerName().trim());
        property.setActive(newActive);

        return toResponse(propertyRepository.save(property));
    }

    /**
     * Deletes a property if it has no rental units.
     * If rental units exist without active leases, deactivates it instead to preserve history.
     * If any rental unit has an active lease, rejects with 409 Conflict.
     */
    @Transactional
    public PropertyResponse deleteOrDeactivateProperty(Long id) {
        Property property = findEntityById(id);

        if (leaseRepository.existsByRentalUnitPropertyPropertyIdAndLeaseStatus(id, LeaseStatus.ACTIVE)) {
            throw new ConflictException("Cannot delete or deactivate property '" + property.getPropertyName()
                    + "' because it has rental units with active leases.");
        }

        if (rentalUnitRepository.existsByPropertyPropertyId(id)) {
            property.setActive(Boolean.FALSE);
            return toResponse(propertyRepository.save(property));
        }

        propertyRepository.delete(property);
        return null;
    }

    @Transactional(readOnly = true)
    public Property findEntityById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + id));
    }

    public PropertyResponse toResponse(Property property) {
        PropertyResponse dto = new PropertyResponse();
        dto.setPropertyId(property.getPropertyId());
        dto.setPropertyCode(property.getPropertyCode());
        dto.setPropertyName(property.getPropertyName());
        dto.setPropertyType(property.getPropertyType());
        dto.setAddress(property.getAddress());
        dto.setCity(property.getCity());
        dto.setManagerName(property.getManagerName());
        dto.setActive(property.getActive());
        dto.setUnitCount(rentalUnitRepository.countByPropertyPropertyId(property.getPropertyId()));
        dto.setHasActiveLease(leaseRepository.existsByRentalUnitPropertyPropertyIdAndLeaseStatus(
                property.getPropertyId(), LeaseStatus.ACTIVE));
        return dto;
    }
}
