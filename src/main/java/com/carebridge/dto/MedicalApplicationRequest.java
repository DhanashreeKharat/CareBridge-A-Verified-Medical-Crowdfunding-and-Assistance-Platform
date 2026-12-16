package com.carebridge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MedicalApplicationRequest {
    private String diseaseName;
    private String diagnosisDetails;
    private String treatmentRequired;
    private String treatmentDescription;
    private BigDecimal estimatedCost;
    private BigDecimal amountAlreadyPaid;
    private String hospitalName;
    private String hospitalRegistrationNumber;
    private String doctorName;
    private String doctorLicense;
    private String insuranceCoverage;
    private String financialSituation;
    private String patientStory;
    private String emergencyLevel;
    private LocalDate expectedTreatmentDate;

    // Getters and Setters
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

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getHospitalRegistrationNumber() { return hospitalRegistrationNumber; }
    public void setHospitalRegistrationNumber(String hospitalRegistrationNumber) { this.hospitalRegistrationNumber = hospitalRegistrationNumber; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorLicense() { return doctorLicense; }
    public void setDoctorLicense(String doctorLicense) { this.doctorLicense = doctorLicense; }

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
}
