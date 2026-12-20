package com.propertyrental.system.dto;

import com.propertyrental.system.entity.MaintenancePriority;
import com.propertyrental.system.entity.MaintenanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class MaintenanceRequestDto {

    @NotNull(message = "Rental unit is required.")
    private Long unitId;

    @NotNull(message = "Tenant is required.")
    private Long tenantId;

    private LocalDate requestDate;

    @NotBlank(message = "Issue category is required.")
    @Size(max = 80, message = "Issue category must not exceed 80 characters.")
    private String issueCategory;

    @NotBlank(message = "Description is required.")
    @Size(max = 1000, message = "Description must not exceed 1000 characters.")
    private String description;

    @NotNull(message = "Priority is required.")
    private MaintenancePriority priority;

    private MaintenanceStatus status;

    @Size(max = 1000, message = "Resolution notes must not exceed 1000 characters.")
    private String resolutionNotes;

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public String getIssueCategory() { return issueCategory; }
    public void setIssueCategory(String issueCategory) { this.issueCategory = issueCategory; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public MaintenancePriority getPriority() { return priority; }
    public void setPriority(MaintenancePriority priority) { this.priority = priority; }
    public MaintenanceStatus getStatus() { return status; }
    public void setStatus(MaintenanceStatus status) { this.status = status; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
}
