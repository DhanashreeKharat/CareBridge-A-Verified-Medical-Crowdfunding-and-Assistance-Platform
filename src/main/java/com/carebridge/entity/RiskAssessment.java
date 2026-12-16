package com.carebridge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_assessments")
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false)
    private MedicalApplication application;

    private int riskScore; // 0 - 100
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL

    private boolean duplicateGovId;
    private boolean duplicateEmailMobile;
    private boolean previousRejection;
    private boolean suspiciousIp;
    private boolean insufficientDocs;

    private String aiRecommendation; // MANUAL_REVIEW_REQUIRED, PROCEED_TO_HOSPITAL_VERIFICATION

    @Column(columnDefinition = "TEXT")
    private String riskSummary;

    @Column(name = "assessed_at", nullable = false, updatable = false)
    private LocalDateTime assessedAt = LocalDateTime.now();

    public RiskAssessment() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MedicalApplication getApplication() { return application; }
    public void setApplication(MedicalApplication application) { this.application = application; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public boolean isDuplicateGovId() { return duplicateGovId; }
    public void setDuplicateGovId(boolean duplicateGovId) { this.duplicateGovId = duplicateGovId; }

    public boolean isDuplicateEmailMobile() { return duplicateEmailMobile; }
    public void setDuplicateEmailMobile(boolean duplicateEmailMobile) { this.duplicateEmailMobile = duplicateEmailMobile; }

    public boolean isPreviousRejection() { return previousRejection; }
    public void setPreviousRejection(boolean previousRejection) { this.previousRejection = previousRejection; }

    public boolean isSuspiciousIp() { return suspiciousIp; }
    public void setSuspiciousIp(boolean suspiciousIp) { this.suspiciousIp = suspiciousIp; }

    public boolean isInsufficientDocs() { return insufficientDocs; }
    public void setInsufficientDocs(boolean insufficientDocs) { this.insufficientDocs = insufficientDocs; }

    public String getAiRecommendation() { return aiRecommendation; }
    public void setAiRecommendation(String aiRecommendation) { this.aiRecommendation = aiRecommendation; }

    public String getRiskSummary() { return riskSummary; }
    public void setRiskSummary(String riskSummary) { this.riskSummary = riskSummary; }

    public LocalDateTime getAssessedAt() { return assessedAt; }
    public void setAssessedAt(LocalDateTime assessedAt) { this.assessedAt = assessedAt; }
}
