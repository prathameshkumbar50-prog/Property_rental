package com.propertyrental.system.service;

import com.propertyrental.system.dto.RentalUnitRequest;
import com.propertyrental.system.dto.RentalUnitResponse;
import com.propertyrental.system.entity.Lease;
import com.propertyrental.system.entity.LeaseStatus;
import com.propertyrental.system.entity.Property;
import com.propertyrental.system.entity.RentalUnit;
import com.propertyrental.system.entity.UnitStatus;
import com.propertyrental.system.exception.BusinessRuleException;
import com.propertyrental.system.exception.ConflictException;
import com.propertyrental.system.exception.ResourceNotFoundException;
import com.propertyrental.system.repository.LeaseRepository;
import com.propertyrental.system.repository.MaintenanceRequestRepository;
import com.propertyrental.system.repository.PropertyRepository;
import com.propertyrental.system.repository.RentalUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RentalUnitService {

    private final RentalUnitRepository rentalUnitRepository;
    private final PropertyRepository propertyRepository;
    private final LeaseRepository leaseRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;

    public RentalUnitService(RentalUnitRepository rentalUnitRepository,
                             PropertyRepository propertyRepository,
                             LeaseRepository leaseRepository,
                             MaintenanceRequestRepository maintenanceRequestRepository) {
        this.rentalUnitRepository = rentalUnitRepository;
        this.propertyRepository = propertyRepository;
        this.leaseRepository = leaseRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<RentalUnitResponse> getAllUnits(Long propertyId, UnitStatus status, String search) {
        String normalized = search != null ? search.trim() : null;
        return rentalUnitRepository.searchUnits(propertyId, status, normalized).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RentalUnitResponse> getUnitsByProperty(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new ResourceNotFoundException("Property not found with ID: " + propertyId);
        }
        return rentalUnitRepository.findByPropertyPropertyIdOrderByUnitNumberAsc(propertyId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RentalUnitResponse getUnitById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public RentalUnitResponse createUnit(RentalUnitRequest request) {
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + request.getPropertyId()));

        if (!Boolean.TRUE.equals(property.getActive())) {
            throw new BusinessRuleException("Cannot add a rental unit to an inactive property.");
        }

        String unitNumber = request.getUnitNumber().trim().toUpperCase();
        if (rentalUnitRepository.existsByPropertyPropertyIdAndUnitNumberIgnoreCase(property.getPropertyId(), unitNumber)) {
            throw new ConflictException("Unit number '" + unitNumber + "' already exists in property '"
                    + property.getPropertyName() + "'.");
        }

        UnitStatus requestedStatus = request.getUnitStatus() != null ? request.getUnitStatus() : UnitStatus.VACANT;
        if (requestedStatus == UnitStatus.OCCUPIED) {
            throw new BusinessRuleException("A new rental unit cannot be marked OCCUPIED directly. Create an active lease to occupy it.");
        }

        RentalUnit unit = new RentalUnit(
                property,
                unitNumber,
                request.getFloor(),
                request.getBedrooms(),
                request.getMonthlyRent(),
                requestedStatus
        );
        return toResponse(rentalUnitRepository.save(unit));
    }

    @Transactional
    public RentalUnitResponse updateUnit(Long id, RentalUnitRequest request) {
        RentalUnit unit = findEntityById(id);
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + request.getPropertyId()));

        String unitNumber = request.getUnitNumber().trim().toUpperCase();
        if (rentalUnitRepository.existsByPropertyPropertyIdAndUnitNumberIgnoreCaseAndUnitIdNot(
                property.getPropertyId(), unitNumber, id)) {
            throw new ConflictException("Another unit with number '" + unitNumber + "' already exists in property '"
                    + property.getPropertyName() + "'.");
        }

        boolean hasActiveLease = leaseRepository.existsByRentalUnitUnitIdAndLeaseStatus(id, LeaseStatus.ACTIVE);
        if (hasActiveLease && !unit.getProperty().getPropertyId().equals(property.getPropertyId())) {
            throw new ConflictException("Cannot reassign a rental unit to another property while an active lease exists.");
        }

        UnitStatus targetStatus = request.getUnitStatus() != null ? request.getUnitStatus() : unit.getUnitStatus();
        if (hasActiveLease && targetStatus != UnitStatus.OCCUPIED) {
            throw new ConflictException("Rental unit has an active lease and must remain OCCUPIED until the lease ends or is cancelled.");
        }
        if (!hasActiveLease && targetStatus == UnitStatus.OCCUPIED) {
            throw new BusinessRuleException("Cannot mark a rental unit OCCUPIED without an active lease.");
        }

        unit.setProperty(property);
        unit.setUnitNumber(unitNumber);
        unit.setFloor(request.getFloor());
        unit.setBedrooms(request.getBedrooms());
        unit.setMonthlyRent(request.getMonthlyRent());
        unit.setUnitStatus(targetStatus);

        return toResponse(rentalUnitRepository.save(unit));
    }

    @Transactional
    public void deleteUnit(Long id) {
        RentalUnit unit = findEntityById(id);

        if (leaseRepository.existsByRentalUnitUnitIdAndLeaseStatus(id, LeaseStatus.ACTIVE)) {
            throw new ConflictException("Cannot delete rental unit '" + unit.getUnitNumber()
                    + "' because it has an active lease.");
        }
        if (leaseRepository.existsByRentalUnitUnitId(id)) {
            throw new ConflictException("Cannot delete rental unit '" + unit.getUnitNumber()
                    + "' because lease history exists. Set its status to INACTIVE instead.");
        }
        if (maintenanceRequestRepository.existsByRentalUnitUnitId(id)) {
            throw new ConflictException("Cannot delete rental unit '" + unit.getUnitNumber()
                    + "' because maintenance request history exists. Set its status to INACTIVE instead.");
        }

        rentalUnitRepository.delete(unit);
    }

    @Transactional(readOnly = true)
    public RentalUnit findEntityById(Long id) {
        return rentalUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + id));
    }

    public RentalUnitResponse toResponse(RentalUnit unit) {
        RentalUnitResponse dto = new RentalUnitResponse();
        dto.setUnitId(unit.getUnitId());
        dto.setPropertyId(unit.getProperty().getPropertyId());
        dto.setPropertyCode(unit.getProperty().getPropertyCode());
        dto.setPropertyName(unit.getProperty().getPropertyName());
        dto.setUnitNumber(unit.getUnitNumber());
        dto.setFloor(unit.getFloor());
        dto.setBedrooms(unit.getBedrooms());
        dto.setMonthlyRent(unit.getMonthlyRent());
        dto.setUnitStatus(unit.getUnitStatus());

        boolean hasHistory = leaseRepository.existsByRentalUnitUnitId(unit.getUnitId());
        List<Lease> activeLeases = leaseRepository.findActiveByUnitIdWithDetails(unit.getUnitId());
        dto.setHasLeaseHistory(hasHistory);
        dto.setHasActiveLease(!activeLeases.isEmpty());
        dto.setActiveLeaseId(activeLeases.isEmpty() ? null : activeLeases.get(0).getLeaseId());
        return dto;
    }
}
