package com.propertyrental.system.controller;

import com.propertyrental.system.dto.RentalUnitRequest;
import com.propertyrental.system.dto.RentalUnitResponse;
import com.propertyrental.system.entity.UnitStatus;
import com.propertyrental.system.service.RentalUnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/units")
public class RentalUnitController {

    private final RentalUnitService rentalUnitService;

    public RentalUnitController(RentalUnitService rentalUnitService) {
        this.rentalUnitService = rentalUnitService;
    }

    @GetMapping
    public ResponseEntity<List<RentalUnitResponse>> getAllUnits(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) UnitStatus status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(rentalUnitService.getAllUnits(propertyId, status, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalUnitResponse> getUnitById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalUnitService.getUnitById(id));
    }

    @PostMapping
    public ResponseEntity<RentalUnitResponse> createUnit(@Valid @RequestBody RentalUnitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalUnitService.createUnit(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RentalUnitResponse> updateUnit(
            @PathVariable Long id,
            @Valid @RequestBody RentalUnitRequest request) {
        return ResponseEntity.ok(rentalUnitService.updateUnit(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUnit(@PathVariable Long id) {
        rentalUnitService.deleteUnit(id);
        return ResponseEntity.noContent().build();
    }
}
