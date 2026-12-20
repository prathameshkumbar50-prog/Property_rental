package com.propertyrental.system.controller;

import com.propertyrental.system.dto.PropertyRequest;
import com.propertyrental.system.dto.PropertyResponse;
import com.propertyrental.system.dto.RentalUnitResponse;
import com.propertyrental.system.service.PropertyService;
import com.propertyrental.system.service.RentalUnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final RentalUnitService rentalUnitService;

    public PropertyController(PropertyService propertyService, RentalUnitService rentalUnitService) {
        this.propertyService = propertyService;
        this.rentalUnitService = rentalUnitService;
    }

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> getAllProperties(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(propertyService.getAllProperties(search, active));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getPropertyById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getPropertyById(id));
    }

    @GetMapping("/{id}/units")
    public ResponseEntity<List<RentalUnitResponse>> getUnitsByProperty(@PathVariable Long id) {
        return ResponseEntity.ok(rentalUnitService.getUnitsByProperty(id));
    }

    @PostMapping
    public ResponseEntity<PropertyResponse> createProperty(@Valid @RequestBody PropertyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createProperty(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> updateProperty(
            @PathVariable Long id,
            @Valid @RequestBody PropertyRequest request) {
        return ResponseEntity.ok(propertyService.updateProperty(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProperty(@PathVariable Long id) {
        PropertyResponse deactivated = propertyService.deleteOrDeactivateProperty(id);
        if (deactivated == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(deactivated);
    }
}
