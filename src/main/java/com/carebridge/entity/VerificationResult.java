package com.carebridge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "verification_results")
public class VerificationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false)
    private MedicalApplication application;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "verifier_id", nullable = false)
    private User verifier;

    private String verifierRole; // DOCTOR, VERIFICATION_OFFICER, ADMIN

    private boolean isDiagnosisVerified;
    private boolean isTreatmentVerified;
    private boolean isCostVerified;
    private boolean isIdentityVerified;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(nullable = false)
    private String decision; // APPROVED, REJECTED, MORE_INFO_REQUIRED

    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public VerificationResult() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MedicalApplication getApplication() { return application; }
    public void setApplication(MedicalApplication application) { this.application = application; }

    public User getVerifier() { return verifier; }
    public void setVerifier(User verifier) { this.verifier = verifier; }

    public String getVerifierRole() { return verifierRole; }
    public void setVerifierRole(String verifierRole) { this.verifierRole = verifierRole; }

    public boolean isDiagnosisVerified() { return isDiagnosisVerified; }
    public void setDiagnosisVerified(boolean diagnosisVerified) { isDiagnosisVerified = diagnosisVerified; }

    public boolean isTreatmentVerified() { return isTreatmentVerified; }
    public void setTreatmentVerified(boolean treatmentVerified) { isTreatmentVerified = treatmentVerified; }

    public boolean isCostVerified() { return isCostVerified; }
    public void setCostVerified(boolean costVerified) { isCostVerified = costVerified; }

    public boolean isIdentityVerified() { return isIdentityVerified; }
    public void setIdentityVerified(boolean identityVerified) { isIdentityVerified = identityVerified; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
