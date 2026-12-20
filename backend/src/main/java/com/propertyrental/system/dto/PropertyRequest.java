package com.propertyrental.system.dto;

import com.propertyrental.system.entity.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PropertyRequest {

    @NotBlank(message = "Property code is required.")
    @Size(max = 30, message = "Property code must not exceed 30 characters.")
    private String propertyCode;

    @NotBlank(message = "Property name is required.")
    @Size(max = 120, message = "Property name must not exceed 120 characters.")
    private String propertyName;

    @NotNull(message = "Property type is required.")
    private PropertyType propertyType;

    @NotBlank(message = "Address is required.")
    @Size(max = 255, message = "Address must not exceed 255 characters.")
    private String address;

    @NotBlank(message = "City is required.")
    @Size(max = 100, message = "City must not exceed 100 characters.")
    private String city;

    @NotBlank(message = "Manager name is required.")
    @Size(max = 100, message = "Manager name must not exceed 100 characters.")
    private String managerName;

    private Boolean active = Boolean.TRUE;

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
}
