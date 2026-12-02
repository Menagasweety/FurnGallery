package com.FurnGallery.model;

import java.time.LocalDateTime;

import com.FurnGallery.util.AppConstant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserDtls {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(unique = true)
    private String email;
    
    private String password;
    private String name;
    private String mobileNumber;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String role;
    
    private Boolean isEnable = true;
    private Boolean accountNonLocked = true;
    private Integer failedAttempt = 0;
    private LocalDateTime lockTime;
    
    // Constructors
    public UserDtls() {
        this.failedAttempt = 0;
        this.isEnable = true;
        this.accountNonLocked = true;
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public Boolean getIsEnable() { return isEnable; }
    public void setIsEnable(Boolean isEnable) { this.isEnable = isEnable; }
    
    public Boolean getAccountNonLocked() { return accountNonLocked; }
    public void setAccountNonLocked(Boolean accountNonLocked) { this.accountNonLocked = accountNonLocked; }
    
    public Integer getFailedAttempt() { return failedAttempt; }
    public void setFailedAttempt(Integer failedAttempt) { this.failedAttempt = failedAttempt; }
    
    public LocalDateTime getLockTime() { return lockTime; }
    public void setLockTime(LocalDateTime lockTime) { this.lockTime = lockTime; }
    
    public boolean isAccountNonLocked() {
        // If user is ADMIN, always return true (never locked)
        if (AppConstant.ROLE_ADMIN.equals(this.role)) {
            return true;
        }
        // For normal users, check the accountNonLocked field
        return this.accountNonLocked;
    }
    
}