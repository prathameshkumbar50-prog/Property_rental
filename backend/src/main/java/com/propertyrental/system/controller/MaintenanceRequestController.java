package com.propertyrental.system.controller;

import com.propertyrental.system.dto.MaintenanceRequestDto;
import com.propertyrental.system.dto.MaintenanceRequestResponse;
import com.propertyrental.system.entity.MaintenancePriority;
import com.propertyrental.system.entity.MaintenanceStatus;
import com.propertyrental.system.service.MaintenanceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance-requests")
public class MaintenanceRequestController {

    private final MaintenanceRequestService maintenanceRequestService;

    public MaintenanceRequestController(MaintenanceRequestService maintenanceRequestService) {
        this.maintenanceRequestService = maintenanceRequestService;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceRequestResponse>> getAllRequests(
            @RequestParam(required = false) MaintenanceStatus status,
            @RequestParam(required = false) MaintenancePriority priority,
            @RequestParam(required = false) Long unitId,
            @RequestParam(required = false) Long tenantId) {
        return ResponseEntity.ok(maintenanceRequestService.getAllRequests(status, priority, unitId, tenantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceRequestResponse> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceRequestService.getRequestById(id));
    }

    @PostMapping
    public ResponseEntity<MaintenanceRequestResponse> createRequest(
            @Valid @RequestBody MaintenanceRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenanceRequestService.createRequest(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceRequestResponse> updateRequest(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRequestDto dto) {
        return ResponseEntity.ok(maintenanceRequestService.updateRequest(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        maintenanceRequestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}
