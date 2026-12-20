package com.propertyrental.system.controller;

import com.propertyrental.system.dto.LeaseResponse;
import com.propertyrental.system.dto.TenantRequest;
import com.propertyrental.system.dto.TenantResponse;
import com.propertyrental.system.service.LeaseService;
import com.propertyrental.system.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    private final TenantService tenantService;
    private final LeaseService leaseService;

    public TenantController(TenantService tenantService, LeaseService leaseService) {
        this.tenantService = tenantService;
        this.leaseService = leaseService;
    }

    @GetMapping
    public ResponseEntity<List<TenantResponse>> getAllTenants(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(tenantService.getAllTenants(search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getTenantById(@PathVariable Long id) {
        return ResponseEntity.ok(tenantService.getTenantById(id));
    }

    @GetMapping("/{id}/leases")
    public ResponseEntity<List<LeaseResponse>> getTenantLeases(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.getLeasesByTenant(id));
    }

    @PostMapping
    public ResponseEntity<TenantResponse> createTenant(@Valid @RequestBody TenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tenantService.createTenant(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> updateTenant(
            @PathVariable Long id,
            @Valid @RequestBody TenantRequest request) {
        return ResponseEntity.ok(tenantService.updateTenant(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.noContent().build();
    }
}
