package com.carebridge.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDate dob;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String country;

    private String govIdType; // AADHAAR, PAN, PASSPORT, VOTER_ID
    private String govIdNumber;
    private String emergencyContact;

    private boolean isIdentityVerified = false;
    private LocalDateTime verifiedAt;

    public Patient() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getGovIdType() { return govIdType; }
    public void setGovIdType(String govIdType) { this.govIdType = govIdType; }

    public String getGovIdNumber() { return govIdNumber; }
    public void setGovIdNumber(String govIdNumber) { this.govIdNumber = govIdNumber; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public boolean isIdentityVerified() { return isIdentityVerified; }
    public void setIdentityVerified(boolean identityVerified) { isIdentityVerified = identityVerified; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }
}
