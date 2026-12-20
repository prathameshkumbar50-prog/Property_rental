package com.propertyrental.system.dto;

import com.propertyrental.system.entity.LeaseStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class LeaseRequest {

    @NotNull(message = "Tenant is required.")
    private Long tenantId;

    @NotNull(message = "Rental unit is required.")
    private Long unitId;

    @NotNull(message = "Start date is required.")
    private LocalDate startDate;

    @NotNull(message = "End date is required.")
    private LocalDate endDate;

    @NotNull(message = "Monthly rent is required.")
    @DecimalMin(value = "0.01", message = "Monthly rent must be greater than zero.")
    @Digits(integer = 10, fraction = 2, message = "Monthly rent must have at most 10 integer digits and 2 decimals.")
    private BigDecimal monthlyRent;

    @NotNull(message = "Deposit amount is required.")
    @DecimalMin(value = "0.00", message = "Deposit amount cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Deposit amount must have at most 10 integer digits and 2 decimals.")
    private BigDecimal depositAmount;

    private LeaseStatus leaseStatus;

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }
    public BigDecimal getDepositAmount() { return depositAmount; }
    public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }
    public LeaseStatus getLeaseStatus() { return leaseStatus; }
    public void setLeaseStatus(LeaseStatus leaseStatus) { this.leaseStatus = leaseStatus; }
}
