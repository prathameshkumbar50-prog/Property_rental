package com.propertyrental.system.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "properties",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_properties_code", columnNames = "property_code")
    }
)
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "property_id")
    private Long propertyId;

    @Column(name = "property_code", nullable = false, length = 30)
    private String propertyCode;

    @Column(name = "property_name", nullable = false, length = 120)
    private String propertyName;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 30)
    private PropertyType propertyType;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "manager_name", nullable = false, length = 100)
    private String managerName;

    @Column(name = "active", nullable = false)
    private Boolean active = Boolean.TRUE;

    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY)
    private List<RentalUnit> rentalUnits = new ArrayList<>();

    public Property() {
    }

    public Property(String propertyCode, String propertyName, PropertyType propertyType,
                    String address, String city, String managerName, Boolean active) {
        this.propertyCode = propertyCode;
        this.propertyName = propertyName;
        this.propertyType = propertyType;
        this.address = address;
        this.city = city;
        this.managerName = managerName;
        this.active = active != null ? active : Boolean.TRUE;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyCode() {
        return propertyCode;
    }

    public void setPropertyCode(String propertyCode) {
        this.propertyCode = propertyCode;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<RentalUnit> getRentalUnits() {
        return rentalUnits;
    }

    public void setRentalUnits(List<RentalUnit> rentalUnits) {
        this.rentalUnits = rentalUnits;
    }
}
