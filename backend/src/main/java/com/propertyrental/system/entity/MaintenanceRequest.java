package com.propertyrental.system.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
    name = "maintenance_requests",
    indexes = {
        @Index(name = "idx_maintenance_unit", columnList = "unit_id"),
        @Index(name = "idx_maintenance_tenant", columnList = "tenant_id"),
        @Index(name = "idx_maintenance_status", columnList = "status"),
        @Index(name = "idx_maintenance_priority", columnList = "priority")
    }
)
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "unit_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_maintenance_unit")
    )
    private RentalUnit rentalUnit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "tenant_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_maintenance_tenant")
    )
    private Tenant tenant;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "issue_category", nullable = false, length = 80)
    private String issueCategory;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private MaintenancePriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaintenanceStatus status = MaintenanceStatus.OPEN;

    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;

    public MaintenanceRequest() {
    }

    public MaintenanceRequest(RentalUnit rentalUnit, Tenant tenant, LocalDate requestDate,
                              String issueCategory, String description, MaintenancePriority priority,
                              MaintenanceStatus status, String resolutionNotes) {
        this.rentalUnit = rentalUnit;
        this.tenant = tenant;
        this.requestDate = requestDate;
        this.issueCategory = issueCategory;
        this.description = description;
        this.priority = priority;
        this.status = status != null ? status : MaintenanceStatus.OPEN;
        this.resolutionNotes = resolutionNotes;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public RentalUnit getRentalUnit() {
        return rentalUnit;
    }

    public void setRentalUnit(RentalUnit rentalUnit) {
        this.rentalUnit = rentalUnit;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public String getIssueCategory() {
        return issueCategory;
    }

    public void setIssueCategory(String issueCategory) {
        this.issueCategory = issueCategory;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MaintenancePriority getPriority() {
        return priority;
    }

    public void setPriority(MaintenancePriority priority) {
        this.priority = priority;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}
