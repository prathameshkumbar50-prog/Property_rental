package com.propertyrental.system.service;

import com.propertyrental.system.dto.MaintenanceRequestDto;
import com.propertyrental.system.dto.MaintenanceRequestResponse;
import com.propertyrental.system.entity.MaintenancePriority;
import com.propertyrental.system.entity.MaintenanceRequest;
import com.propertyrental.system.entity.MaintenanceStatus;
import com.propertyrental.system.entity.RentalUnit;
import com.propertyrental.system.entity.Tenant;
import com.propertyrental.system.exception.BusinessRuleException;
import com.propertyrental.system.exception.ConflictException;
import com.propertyrental.system.exception.ResourceNotFoundException;
import com.propertyrental.system.repository.MaintenanceRequestRepository;
import com.propertyrental.system.repository.RentalUnitRepository;
import com.propertyrental.system.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MaintenanceRequestService {

    private static final Map<MaintenanceStatus, Set<MaintenanceStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(MaintenanceStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(MaintenanceStatus.OPEN,
                EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.ASSIGNED, MaintenanceStatus.IN_PROGRESS));
        ALLOWED_TRANSITIONS.put(MaintenanceStatus.ASSIGNED,
                EnumSet.of(MaintenanceStatus.ASSIGNED, MaintenanceStatus.IN_PROGRESS, MaintenanceStatus.RESOLVED));
        ALLOWED_TRANSITIONS.put(MaintenanceStatus.IN_PROGRESS,
                EnumSet.of(MaintenanceStatus.IN_PROGRESS, MaintenanceStatus.ASSIGNED, MaintenanceStatus.RESOLVED));
        ALLOWED_TRANSITIONS.put(MaintenanceStatus.RESOLVED,
                EnumSet.of(MaintenanceStatus.RESOLVED));
    }

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final RentalUnitRepository rentalUnitRepository;
    private final TenantRepository tenantRepository;

    public MaintenanceRequestService(MaintenanceRequestRepository maintenanceRequestRepository,
                                     RentalUnitRepository rentalUnitRepository,
                                     TenantRepository tenantRepository) {
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.rentalUnitRepository = rentalUnitRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getAllRequests(MaintenanceStatus status,
                                                           MaintenancePriority priority,
                                                           Long unitId,
                                                           Long tenantId) {
        return maintenanceRequestRepository.searchRequests(status, priority, unitId, tenantId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaintenanceRequestResponse getRequestById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public MaintenanceRequestResponse createRequest(MaintenanceRequestDto dto) {
        RentalUnit unit = rentalUnitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + dto.getUnitId()));
        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + dto.getTenantId()));

        if (dto.getStatus() != null && dto.getStatus() != MaintenanceStatus.OPEN) {
            throw new BusinessRuleException("New maintenance requests must be created with status OPEN.");
        }

        LocalDate requestDate = dto.getRequestDate() != null ? dto.getRequestDate() : LocalDate.now();
        String notes = dto.getResolutionNotes() != null && !dto.getResolutionNotes().isBlank()
                ? dto.getResolutionNotes().trim() : null;

        MaintenanceRequest request = new MaintenanceRequest(
                unit,
                tenant,
                requestDate,
                dto.getIssueCategory().trim(),
                dto.getDescription().trim(),
                dto.getPriority(),
                MaintenanceStatus.OPEN,
                notes
        );
        return toResponse(maintenanceRequestRepository.save(request));
    }

    @Transactional
    public MaintenanceRequestResponse updateRequest(Long id, MaintenanceRequestDto dto) {
        MaintenanceRequest existing = findEntityById(id);

        RentalUnit unit = rentalUnitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental unit not found with ID: " + dto.getUnitId()));
        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + dto.getTenantId()));

        MaintenanceStatus targetStatus = dto.getStatus() != null ? dto.getStatus() : existing.getStatus();
        validateStatusTransition(existing.getStatus(), targetStatus);

        String notes = dto.getResolutionNotes() != null && !dto.getResolutionNotes().isBlank()
                ? dto.getResolutionNotes().trim() : null;

        if (targetStatus == MaintenanceStatus.RESOLVED && notes == null) {
            throw new BusinessRuleException("Resolution notes are required when marking a maintenance request as RESOLVED.");
        }

        existing.setRentalUnit(unit);
        existing.setTenant(tenant);
        if (dto.getRequestDate() != null) {
            existing.setRequestDate(dto.getRequestDate());
        }
        existing.setIssueCategory(dto.getIssueCategory().trim());
        existing.setDescription(dto.getDescription().trim());
        existing.setPriority(dto.getPriority());
        existing.setStatus(targetStatus);
        existing.setResolutionNotes(notes);

        return toResponse(maintenanceRequestRepository.save(existing));
    }

    @Transactional
    public void deleteRequest(Long id) {
        MaintenanceRequest existing = findEntityById(id);
        if (existing.getStatus() != MaintenanceStatus.OPEN) {
            throw new ConflictException("Only OPEN maintenance requests can be deleted. Current status: "
                    + existing.getStatus() + ".");
        }
        maintenanceRequestRepository.delete(existing);
    }

    private void validateStatusTransition(MaintenanceStatus from, MaintenanceStatus to) {
        Set<MaintenanceStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(MaintenanceStatus.class));
        if (!allowed.contains(to)) {
            throw new ConflictException(String.format(
                    "Invalid maintenance status transition from %s to %s. Allowed transitions from %s: %s.",
                    from, to, from, allowed));
        }
    }

    @Transactional(readOnly = true)
    public MaintenanceRequest findEntityById(Long id) {
        return maintenanceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found with ID: " + id));
    }

    public MaintenanceRequestResponse toResponse(MaintenanceRequest req) {
        MaintenanceRequestResponse dto = new MaintenanceRequestResponse();
        dto.setRequestId(req.getRequestId());
        dto.setUnitId(req.getRentalUnit().getUnitId());
        dto.setUnitNumber(req.getRentalUnit().getUnitNumber());
        dto.setPropertyId(req.getRentalUnit().getProperty().getPropertyId());
        dto.setPropertyName(req.getRentalUnit().getProperty().getPropertyName());
        dto.setTenantId(req.getTenant().getTenantId());
        dto.setTenantCode(req.getTenant().getTenantCode());
        dto.setTenantName(req.getTenant().getFullName());
        dto.setRequestDate(req.getRequestDate());
        dto.setIssueCategory(req.getIssueCategory());
        dto.setDescription(req.getDescription());
        dto.setPriority(req.getPriority());
        dto.setStatus(req.getStatus());
        dto.setResolutionNotes(req.getResolutionNotes());
        return dto;
    }
}
