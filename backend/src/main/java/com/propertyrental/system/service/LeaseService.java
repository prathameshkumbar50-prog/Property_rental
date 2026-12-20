package com.propertyrental.system.service;

import com.propertyrental.system.dto.LeaseRequest;
import com.propertyrental.system.dto.LeaseResponse;
import com.propertyrental.system.entity.Lease;
import com.propertyrental.system.entity.LeaseStatus;
import com.propertyrental.system.entity.RentalUnit;
import com.propertyrental.system.entity.Tenant;
import com.propertyrental.system.entity.UnitStatus;
import com.propertyrental.system.exception.BusinessRuleException;
import com.propertyrental.system.exception.ConflictException;
import com.propertyrental.system.exception.ResourceNotFoundException;
import com.propertyrental.system.repository.LeaseRepository;
import com.propertyrental.system.repository.RentalUnitRepository;
import com.propertyrental.system.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaseService {

    private final LeaseRepository leaseRepository;
    private final RentalUnitRepository rentalUnitRepository;
    private final TenantRepository tenantRepository;

    public LeaseService(LeaseRepository leaseRepository,
                        RentalUnitRepository rentalUnitRepository,
                        TenantRepository tenantRepository) {
        this.leaseRepository = leaseRepository;
        this.rentalUnitRepository = rentalUnitRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<LeaseResponse> getAllLeases(LeaseStatus status, Long unitId, Long tenantId, Integer expiringDays) {
        LocalDate today = LocalDate.now();
        LocalDate expiringBefore = (expiringDays != null && expiringDays > 0) ? today.plusDays(expiringDays) : null;
        return leaseRepository.searchLeases(status, unitId, tenantId, today, expiringBefore).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaseResponse> getLeasesByTenant(Long tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found with ID: " + tenantId);
        }
        return leaseRepository.findByTenantIdWithDetails(tenantId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaseResponse getLeaseById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public LeaseResponse createLease(LeaseRequest request) {
        validateLeaseDates(request.getStartDate(), request.getEndDate());

        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + request.getTenantId()));

        RentalUnit unit = rentalUnitRepository.findByIdForUpdate(request.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + request.getUnitId()));

        if (!Boolean.TRUE.equals(unit.getProperty().getActive())) {
            throw new ConflictException("Cannot create a lease for a unit belonging to an inactive property.");
        }
        if (unit.getUnitStatus() == UnitStatus.INACTIVE) {
            throw new ConflictException("Cannot create a lease for an INACTIVE rental unit.");
        }

        LeaseStatus status = request.getLeaseStatus() != null ? request.getLeaseStatus() : LeaseStatus.ACTIVE;

        if (status == LeaseStatus.ACTIVE) {
            ensureNoOverlappingActiveLease(unit.getUnitId(), request.getStartDate(), request.getEndDate(), null);
        }

        Lease lease = new Lease(
                tenant,
                unit,
                request.getStartDate(),
                request.getEndDate(),
                request.getMonthlyRent(),
                request.getDepositAmount(),
                status
        );

        Lease saved = leaseRepository.save(lease);
        syncUnitOccupancy(unit);
        return toResponse(saved);
    }

    @Transactional
    public LeaseResponse updateLease(Long id, LeaseRequest request) {
        validateLeaseDates(request.getStartDate(), request.getEndDate());

        Lease existing = findEntityById(id);
        LeaseStatus currentStatus = existing.getLeaseStatus();
        LeaseStatus targetStatus = request.getLeaseStatus() != null ? request.getLeaseStatus() : currentStatus;

        if (isTerminalStatus(currentStatus) && targetStatus != currentStatus) {
            throw new ConflictException("Cannot change status of a lease that is already " + currentStatus + ".");
        }

        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + request.getTenantId()));

        RentalUnit previousUnit = existing.getRentalUnit();
        RentalUnit targetUnit = rentalUnitRepository.findByIdForUpdate(request.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + request.getUnitId()));

        boolean unitChanged = !previousUnit.getUnitId().equals(targetUnit.getUnitId());
        if (unitChanged && targetUnit.getUnitStatus() == UnitStatus.INACTIVE) {
            throw new ConflictException("Cannot move a lease to an INACTIVE rental unit.");
        }

        if (targetStatus == LeaseStatus.ACTIVE) {
            ensureNoOverlappingActiveLease(targetUnit.getUnitId(), request.getStartDate(), request.getEndDate(), existing.getLeaseId());
        }

        existing.setTenant(tenant);
        existing.setRentalUnit(targetUnit);
        existing.setStartDate(request.getStartDate());
        existing.setEndDate(request.getEndDate());
        existing.setMonthlyRent(request.getMonthlyRent());
        existing.setDepositAmount(request.getDepositAmount());
        existing.setLeaseStatus(targetStatus);

        Lease saved = leaseRepository.save(existing);

        syncUnitOccupancy(targetUnit);
        if (unitChanged) {
            syncUnitOccupancy(previousUnit);
        }

        return toResponse(saved);
    }

    /**
     * Cancels an active lease instead of hard-deleting historical lease records.
     * Re-evaluates rental unit occupancy so it becomes VACANT if no other active lease exists.
     */
    @Transactional
    public LeaseResponse cancelLease(Long id) {
        Lease lease = findEntityById(id);
        if (isTerminalStatus(lease.getLeaseStatus())) {
            throw new ConflictException("Lease #" + id + " is already closed with status " + lease.getLeaseStatus() + ".");
        }

        RentalUnit unit = rentalUnitRepository.findByIdForUpdate(lease.getRentalUnit().getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + lease.getRentalUnit().getUnitId()));

        lease.setLeaseStatus(LeaseStatus.CANCELLED);
        Lease saved = leaseRepository.save(lease);
        syncUnitOccupancy(unit);
        return toResponse(saved);
    }

    private void validateLeaseDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessRuleException("Both start date and end date are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException("Lease end date cannot be before start date.");
        }
    }

    private void ensureNoOverlappingActiveLease(Long unitId, LocalDate startDate, LocalDate endDate, Long excludeLeaseId) {
        List<Lease> overlaps = leaseRepository.findOverlappingActiveLeases(unitId, startDate, endDate, excludeLeaseId);
        if (!overlaps.isEmpty()) {
            Lease conflict = overlaps.get(0);
            throw new ConflictException(String.format(
                    "Rental unit already has an overlapping active lease (Lease #%d: %s to %s).",
                    conflict.getLeaseId(), conflict.getStartDate(), conflict.getEndDate()));
        }
    }

    private void syncUnitOccupancy(RentalUnit unit) {
        boolean hasActiveLease = leaseRepository.existsByRentalUnitUnitIdAndLeaseStatus(unit.getUnitId(), LeaseStatus.ACTIVE);
        if (hasActiveLease) {
            if (unit.getUnitStatus() != UnitStatus.OCCUPIED) {
                unit.setUnitStatus(UnitStatus.OCCUPIED);
                rentalUnitRepository.save(unit);
            }
        } else if (unit.getUnitStatus() == UnitStatus.OCCUPIED) {
            unit.setUnitStatus(UnitStatus.VACANT);
            rentalUnitRepository.save(unit);
        }
    }

    private boolean isTerminalStatus(LeaseStatus status) {
        return status == LeaseStatus.CANCELLED || status == LeaseStatus.EXPIRED || status == LeaseStatus.TERMINATED;
    }

    @Transactional(readOnly = true)
    public Lease findEntityById(Long id) {
        return leaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lease not found with ID: " + id));
    }

    public LeaseResponse toResponse(Lease lease) {
        LeaseResponse dto = new LeaseResponse();
        dto.setLeaseId(lease.getLeaseId());
        dto.setTenantId(lease.getTenant().getTenantId());
        dto.setTenantCode(lease.getTenant().getTenantCode());
        dto.setTenantName(lease.getTenant().getFullName());
        dto.setUnitId(lease.getRentalUnit().getUnitId());
        dto.setUnitNumber(lease.getRentalUnit().getUnitNumber());
        dto.setPropertyId(lease.getRentalUnit().getProperty().getPropertyId());
        dto.setPropertyCode(lease.getRentalUnit().getProperty().getPropertyCode());
        dto.setPropertyName(lease.getRentalUnit().getProperty().getPropertyName());
        dto.setStartDate(lease.getStartDate());
        dto.setEndDate(lease.getEndDate());
        dto.setMonthlyRent(lease.getMonthlyRent());
        dto.setDepositAmount(lease.getDepositAmount());
        dto.setLeaseStatus(lease.getLeaseStatus());
        if (lease.getLeaseStatus() == LeaseStatus.ACTIVE && lease.getEndDate() != null) {
            dto.setDaysUntilExpiry(ChronoUnit.DAYS.between(LocalDate.now(), lease.getEndDate()));
        }
        return dto;
    }
}
