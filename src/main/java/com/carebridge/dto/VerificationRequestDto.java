package com.carebridge.dto;

public class VerificationRequestDto {
    private boolean diagnosisVerified;
    private boolean treatmentVerified;
    private boolean costVerified;
    private boolean identityVerified;
    private String remarks;
    private String decision; // APPROVED, REJECTED, MORE_INFO_REQUIRED

    public boolean isDiagnosisVerified() { return diagnosisVerified; }
    public void setDiagnosisVerified(boolean diagnosisVerified) { this.diagnosisVerified = diagnosisVerified; }

    public boolean isTreatmentVerified() { return treatmentVerified; }
    public void setTreatmentVerified(boolean treatmentVerified) { this.treatmentVerified = treatmentVerified; }

    public boolean isCostVerified() { return costVerified; }
    public void setCostVerified(boolean costVerified) { this.costVerified = costVerified; }

    public boolean isIdentityVerified() { return identityVerified; }
    public void setIdentityVerified(boolean identityVerified) { this.identityVerified = identityVerified; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
}
