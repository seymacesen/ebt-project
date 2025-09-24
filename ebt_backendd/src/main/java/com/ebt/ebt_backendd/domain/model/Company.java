package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "companies",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"name"}, name = "uk_company_name")
       })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_type", nullable = false, length = 20)
    private CompanyType companyType;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    // Manual getters and setters for basic fields
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CompanyType getCompanyType() {
        return companyType;
    }

    public void setCompanyType(CompanyType companyType) {
        this.companyType = companyType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Manual getter for isActive
    public Boolean getIsActive() {
        return isActive;
    }

    // Manual setter for isActive
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    // Manual getter for isVerified
    public Boolean getIsVerified() {
        return isVerified;
    }

    // Manual setter for isVerified
    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (isVerified == null) {
            isVerified = false;
        }
    }
}
