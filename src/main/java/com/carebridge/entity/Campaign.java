package com.carebridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private MedicalApplication application;

    @Column(nullable = false)
    private BigDecimal requiredAmount;

    @Column(nullable = false)
    private BigDecimal collectedAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private int donorCount = 0;

    private String status = "ACTIVE"; // ACTIVE, PAUSED, COMPLETED, CANCELLED

    @Column(name = "start_date", nullable = false, updatable = false)
    private LocalDateTime startDate = LocalDateTime.now();

    private LocalDateTime endDate;

    public Campaign() {}

    public Campaign(MedicalApplication application, BigDecimal requiredAmount) {
        this.application = application;
        this.requiredAmount = requiredAmount;
        this.collectedAmount = BigDecimal.ZERO;
        this.donorCount = 0;
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MedicalApplication getApplication() { return application; }
    public void setApplication(MedicalApplication application) { this.application = application; }

    public BigDecimal getRequiredAmount() { return requiredAmount; }
    public void setRequiredAmount(BigDecimal requiredAmount) { this.requiredAmount = requiredAmount; }

    public BigDecimal getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(BigDecimal collectedAmount) { this.collectedAmount = collectedAmount; }

    public int getDonorCount() { return donorCount; }
    public void setDonorCount(int donorCount) { this.donorCount = donorCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
}
