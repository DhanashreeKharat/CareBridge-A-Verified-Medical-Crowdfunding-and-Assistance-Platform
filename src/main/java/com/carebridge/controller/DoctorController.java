package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private MedicalDocumentRepository documentRepository;

    @Autowired
    private VerificationResultRepository verificationResultRepository;

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/pending-cases")
    public ResponseEntity<ApiResponse> getPendingCases() {
        List<MedicalApplication> cases = applicationRepository.findAll().stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SUBMITTED ||
                             a.getStatus() == ApplicationStatus.IDENTITY_VERIFIED ||
                             a.getStatus() == ApplicationStatus.MEDICAL_VERIFICATION_PENDING ||
                             a.getStatus() == ApplicationStatus.HOSPITAL_VERIFICATION_PENDING)
                .toList();
        return ResponseEntity.ok(new ApiResponse(true, "Pending cases for hospital verification", cases));
    }

    @PostMapping("/verify/{applicationId}")
    public ResponseEntity<ApiResponse> verifyCase(
            @PathVariable Long applicationId,
            @RequestBody VerificationRequestDto dto,
            Authentication authentication) {

        User verifier = userRepository.findByEmail(authentication.getName()).orElseThrow();
        MedicalApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found!"));

        VerificationResult result = new VerificationResult();
        result.setApplication(app);
        result.setVerifier(verifier);
        result.setVerifierRole(verifier.getRole().name());
        result.setDiagnosisVerified(dto.isDiagnosisVerified());
        result.setTreatmentVerified(dto.isTreatmentVerified());
        result.setCostVerified(dto.isCostVerified());
        result.setRemarks(dto.getRemarks());
        result.setDecision(dto.getDecision());

        verificationResultRepository.save(result);

        if ("APPROVED".equalsIgnoreCase(dto.getDecision())) {
            app.setStatus(ApplicationStatus.UNDER_ADMIN_REVIEW);
        } else if ("MORE_INFO_REQUIRED".equalsIgnoreCase(dto.getDecision())) {
            app.setStatus(ApplicationStatus.ADDITIONAL_DOCUMENTS_REQUIRED);
        } else {
            app.setStatus(ApplicationStatus.REJECTED);
        }

        applicationRepository.save(app);

        auditLogService.logAction(verifier.getEmail(), verifier.getRole().name(), "DOCTOR_VERIFY", "MedicalApplication", app.getCaseNumber(), "127.0.0.1", "Doctor decision: " + dto.getDecision() + " | Remarks: " + dto.getRemarks());

        return ResponseEntity.ok(new ApiResponse(true, "Hospital verification submitted successfully!", app));
    }
}
