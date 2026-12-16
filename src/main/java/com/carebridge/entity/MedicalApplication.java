package com.carebridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_applications")
public class MedicalApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String caseNumber; // MED-2026-IN-000124

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @Column(nullable = false)
    private String diseaseName;

    @Column(columnDefinition = "TEXT")
    private String diagnosisDetails;

    @Column(columnDefinition = "TEXT")
    private String treatmentRequired;

    @Column(columnDefinition = "TEXT")
    private String treatmentDescription;

    @Column(nullable = false)
    private BigDecimal estimatedCost;

    private BigDecimal amountAlreadyPaid = BigDecimal.ZERO;
    private BigDecimal amountRequired;

    private String insuranceCoverage;
    @Column(columnDefinition = "TEXT")
    private String financialSituation;

    @Column(columnDefinition = "TEXT")
    private String patientStory;

    private String emergencyLevel; // CRITICAL, HIGH, MEDIUM, LOW
    private LocalDate expectedTreatmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    public MedicalApplication() {}

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCaseNumber() { return caseNumber; }
    public void setCaseNumber(String caseNumber) { this.caseNumber = caseNumber; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getDiagnosisDetails() { return diagnosisDetails; }
    public void setDiagnosisDetails(String diagnosisDetails) { this.diagnosisDetails = diagnosisDetails; }

    public String getTreatmentRequired() { return treatmentRequired; }
    public void setTreatmentRequired(String treatmentRequired) { this.treatmentRequired = treatmentRequired; }

    public String getTreatmentDescription() { return treatmentDescription; }
    public void setTreatmentDescription(String treatmentDescription) { this.treatmentDescription = treatmentDescription; }

    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }

    public BigDecimal getAmountAlreadyPaid() { return amountAlreadyPaid; }
    public void setAmountAlreadyPaid(BigDecimal amountAlreadyPaid) { this.amountAlreadyPaid = amountAlreadyPaid; }

    public BigDecimal getAmountRequired() { return amountRequired; }
    public void setAmountRequired(BigDecimal amountRequired) { this.amountRequired = amountRequired; }

    public String getInsuranceCoverage() { return insuranceCoverage; }
    public void setInsuranceCoverage(String insuranceCoverage) { this.insuranceCoverage = insuranceCoverage; }

    public String getFinancialSituation() { return financialSituation; }
    public void setFinancialSituation(String financialSituation) { this.financialSituation = financialSituation; }

    public String getPatientStory() { return patientStory; }
    public void setPatientStory(String patientStory) { this.patientStory = patientStory; }

    public String getEmergencyLevel() { return emergencyLevel; }
    public void setEmergencyLevel(String emergencyLevel) { this.emergencyLevel = emergencyLevel; }

    public LocalDate getExpectedTreatmentDate() { return expectedTreatmentDate; }
    public void setExpectedTreatmentDate(LocalDate expectedTreatmentDate) { this.expectedTreatmentDate = expectedTreatmentDate; }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
