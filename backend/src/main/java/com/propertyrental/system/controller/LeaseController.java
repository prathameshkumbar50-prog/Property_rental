package com.propertyrental.system.controller;

import com.propertyrental.system.dto.LeaseRequest;
import com.propertyrental.system.dto.LeaseResponse;
import com.propertyrental.system.entity.LeaseStatus;
import com.propertyrental.system.service.LeaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leases")
public class LeaseController {

    private final LeaseService leaseService;

    public LeaseController(LeaseService leaseService) {
        this.leaseService = leaseService;
    }

    @GetMapping
    public ResponseEntity<List<LeaseResponse>> getAllLeases(
            @RequestParam(required = false) LeaseStatus status,
            @RequestParam(required = false) Long unitId,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Integer expiringDays) {
        return ResponseEntity.ok(leaseService.getAllLeases(status, unitId, tenantId, expiringDays));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaseResponse> getLeaseById(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.getLeaseById(id));
    }

    @PostMapping
    public ResponseEntity<LeaseResponse> createLease(@Valid @RequestBody LeaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaseService.createLease(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeaseResponse> updateLease(
            @PathVariable Long id,
            @Valid @RequestBody LeaseRequest request) {
        return ResponseEntity.ok(leaseService.updateLease(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<LeaseResponse> cancelLease(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.cancelLease(id));
    }
}
