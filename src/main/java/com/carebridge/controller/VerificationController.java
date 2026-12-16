package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Autowired
    private VerificationResultRepository verificationResultRepository;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse> getPendingVerificationList() {
        List<MedicalApplication> list = applicationRepository.findAll();
        return ResponseEntity.ok(new ApiResponse(true, "Pending verification applications", list));
    }

    @PostMapping("/review/{applicationId}")
    public ResponseEntity<ApiResponse> reviewApplication(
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
        result.setIdentityVerified(dto.isIdentityVerified());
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

        auditLogService.logAction(verifier.getEmail(), verifier.getRole().name(), "OFFICER_REVIEW", "MedicalApplication", app.getCaseNumber(), "127.0.0.1", "Verification Officer decision: " + dto.getDecision());

        return ResponseEntity.ok(new ApiResponse(true, "Verification review completed!", app));
    }

    @GetMapping("/reassess-risk/{applicationId}")
    public ResponseEntity<ApiResponse> reassessRisk(@PathVariable Long applicationId) {
        MedicalApplication app = applicationRepository.findById(applicationId).orElseThrow();
        RiskAssessment assessment = fraudDetectionService.evaluateApplicationRisk(app);
        return ResponseEntity.ok(new ApiResponse(true, "Risk reassessed", assessment));
    }
}
