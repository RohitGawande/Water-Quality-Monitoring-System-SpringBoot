package com.wqms.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Date;

@Entity
@Table(name = "users" )
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;
    @NotBlank
    @Size(max = 150)
    @Column(length = 150, nullable = false)
    private String fullName;
    @NotBlank
    @Email
    @Size(max = 190)
    @Column(length = 190, nullable = false, unique = true)
    private String email;
    @NotBlank
    @Pattern(regexp = "[0-9]{10}")
    @Column(length = 20, nullable = false)
    private String mobile;
    @NotBlank
    @Column(nullable = false, length = 255)
    private String password;
    @Column(columnDefinition = "TEXT")
    @Size(max = 2000)
    private String address;
    @Size(max = 100)
    @Column(length = 100)
    private String city;
    @Size(max = 150)
    @Column(length = 150)
    private String location;
    @Pattern(regexp = "^$|[0-9]{6}")
    @Column(length = 20)
    private String pincode;
    @Column(name = "is_active")
    private boolean active;
    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;
    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;
    
    // Constructors
    public User() {}
    
    public User(String fullName, String email, String mobile, String password, 
                String address, String city, String location, String pincode) {
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
        this.address = address;
        this.city = city;
        this.location = location;
        this.pincode = pincode;
        this.active = true;
    }
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}


