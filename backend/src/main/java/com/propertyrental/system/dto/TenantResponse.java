package com.propertyrental.system.dto;

public class TenantResponse {

    private Long tenantId;
    private String tenantCode;
    private String fullName;
    private String phone;
    private String email;
    private String currentAddress;
    private long leaseCount;
    private boolean hasLeaseHistory;

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public String getTenantCode() { return tenantCode; }
    public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCurrentAddress() { return currentAddress; }
    public void setCurrentAddress(String currentAddress) { this.currentAddress = currentAddress; }
    public long getLeaseCount() { return leaseCount; }
    public void setLeaseCount(long leaseCount) { this.leaseCount = leaseCount; }
    public boolean isHasLeaseHistory() { return hasLeaseHistory; }
    public void setHasLeaseHistory(boolean hasLeaseHistory) { this.hasLeaseHistory = hasLeaseHistory; }
}
