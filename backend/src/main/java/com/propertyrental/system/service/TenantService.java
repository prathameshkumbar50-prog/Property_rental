package com.propertyrental.system.service;

import com.propertyrental.system.dto.TenantRequest;
import com.propertyrental.system.dto.TenantResponse;
import com.propertyrental.system.entity.Tenant;
import com.propertyrental.system.exception.ConflictException;
import com.propertyrental.system.exception.ResourceNotFoundException;
import com.propertyrental.system.repository.LeaseRepository;
import com.propertyrental.system.repository.MaintenanceRequestRepository;
import com.propertyrental.system.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final LeaseRepository leaseRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;

    public TenantService(TenantRepository tenantRepository,
                         LeaseRepository leaseRepository,
                         MaintenanceRequestRepository maintenanceRequestRepository) {
        this.tenantRepository = tenantRepository;
        this.leaseRepository = leaseRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> getAllTenants(String search) {
        String normalized = search != null ? search.trim() : null;
        return tenantRepository.searchTenants(normalized).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantResponse getTenantById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public TenantResponse createTenant(TenantRequest request) {
        String code = request.getTenantCode().trim().toUpperCase();
        String email = request.getEmail().trim().toLowerCase();

        if (tenantRepository.existsByTenantCodeIgnoreCase(code)) {
            throw new ConflictException("A tenant with code '" + code + "' already exists.");
        }
        if (tenantRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A tenant with email '" + email + "' already exists.");
        }

        Tenant tenant = new Tenant(
                code,
                request.getFullName().trim(),
                request.getPhone().trim(),
                email,
                request.getCurrentAddress().trim()
        );
        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional
    public TenantResponse updateTenant(Long id, TenantRequest request) {
        Tenant tenant = findEntityById(id);
        String code = request.getTenantCode().trim().toUpperCase();
        String email = request.getEmail().trim().toLowerCase();

        if (tenantRepository.existsByTenantCodeIgnoreCaseAndTenantIdNot(code, id)) {
            throw new ConflictException("Another tenant with code '" + code + "' already exists.");
        }
        if (tenantRepository.existsByEmailIgnoreCaseAndTenantIdNot(email, id)) {
            throw new ConflictException("Another tenant with email '" + email + "' already exists.");
        }

        tenant.setTenantCode(code);
        tenant.setFullName(request.getFullName().trim());
        tenant.setPhone(request.getPhone().trim());
        tenant.setEmail(email);
        tenant.setCurrentAddress(request.getCurrentAddress().trim());

        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional
    public void deleteTenant(Long id) {
        Tenant tenant = findEntityById(id);

        if (leaseRepository.existsByTenantTenantId(id)) {
            throw new ConflictException("Cannot delete tenant '" + tenant.getFullName()
                    + "' because lease history exists. Tenant records must be retained.");
        }
        if (maintenanceRequestRepository.existsByTenantTenantId(id)) {
            throw new ConflictException("Cannot delete tenant '" + tenant.getFullName()
                    + "' because maintenance request history exists.");
        }

        tenantRepository.delete(tenant);
    }

    @Transactional(readOnly = true)
    public Tenant findEntityById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with ID: " + id));
    }

    public TenantResponse toResponse(Tenant tenant) {
        long leaseCount = leaseRepository.countByTenantTenantId(tenant.getTenantId());
        TenantResponse dto = new TenantResponse();
        dto.setTenantId(tenant.getTenantId());
        dto.setTenantCode(tenant.getTenantCode());
        dto.setFullName(tenant.getFullName());
        dto.setPhone(tenant.getPhone());
        dto.setEmail(tenant.getEmail());
        dto.setCurrentAddress(tenant.getCurrentAddress());
        dto.setLeaseCount(leaseCount);
        dto.setHasLeaseHistory(leaseCount > 0);
        return dto;
    }
}
