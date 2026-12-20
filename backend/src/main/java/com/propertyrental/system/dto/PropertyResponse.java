package com.propertyrental.system.dto;

import com.propertyrental.system.entity.PropertyType;

public class PropertyResponse {

    private Long propertyId;
    private String propertyCode;
    private String propertyName;
    private PropertyType propertyType;
    private String address;
    private String city;
    private String managerName;
    private Boolean active;
    private long unitCount;
    private boolean hasActiveLease;

    public Long getPropertyId() { return propertyId; }
    public void setPropertyId(Long propertyId) { this.propertyId = propertyId; }
    public String getPropertyCode() { return propertyCode; }
    public void setPropertyCode(String propertyCode) { this.propertyCode = propertyCode; }
    public String getPropertyName() { return propertyName; }
    public void setPropertyName(String propertyName) { this.propertyName = propertyName; }
    public PropertyType getPropertyType() { return propertyType; }
    public void setPropertyType(PropertyType propertyType) { this.propertyType = propertyType; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public long getUnitCount() { return unitCount; }
    public void setUnitCount(long unitCount) { this.unitCount = unitCount; }
    public boolean isHasActiveLease() { return hasActiveLease; }
    public void setHasActiveLease(boolean hasActiveLease) { this.hasActiveLease = hasActiveLease; }
}
