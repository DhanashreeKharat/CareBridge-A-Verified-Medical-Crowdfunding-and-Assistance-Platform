package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/dashboard-stats")
    public ResponseEntity<ApiResponse> getDashboardStats() {
        long totalPatients = patientRepository.count();
        long totalDonors = userRepository.findByRole(RoleName.ROLE_DONOR).size();
        long pendingApps = applicationRepository.countByStatus(ApplicationStatus.UNDER_ADMIN_REVIEW) +
                           applicationRepository.countByStatus(ApplicationStatus.SUBMITTED);
        long approvedCases = applicationRepository.countByStatus(ApplicationStatus.APPROVED);
        long rejectedCases = applicationRepository.countByStatus(ApplicationStatus.REJECTED);
        long activeCampaigns = campaignRepository.findByStatus("ACTIVE").size();

        BigDecimal totalFunds = campaignRepository.findAll().stream()
                .map(Campaign::getCollectedAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long highRiskCases = riskAssessmentRepository.findAll().stream()
                .filter(r -> "HIGH".equalsIgnoreCase(r.getRiskLevel()) || "CRITICAL".equalsIgnoreCase(r.getRiskLevel()))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPatients", totalPatients);
        stats.put("totalDonors", totalDonors);
        stats.put("pendingApplications", pendingApps);
        stats.put("approvedCases", approvedCases);
        stats.put("rejectedCases", rejectedCases);
        stats.put("activeCampaigns", activeCampaigns);
        stats.put("totalFundsRaised", totalFunds);
        stats.put("highRiskCases", highRiskCases);

        return ResponseEntity.ok(new ApiResponse(true, "Dashboard stats fetched", stats));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse> getAllApplications() {
        List<MedicalApplication> list = applicationRepository.findAll();
        return ResponseEntity.ok(new ApiResponse(true, "All applications fetched", list));
    }

    @PostMapping("/approve/{applicationId}")
    public ResponseEntity<ApiResponse> approveApplication(@PathVariable Long applicationId, Authentication authentication) {
        User admin = userRepository.findByEmail(authentication.getName()).orElseThrow();
        MedicalApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found!"));

        app.setStatus(ApplicationStatus.APPROVED);
        applicationRepository.save(app);

        // Auto-create or activate public fundraising campaign
        Optional<Campaign> existingCamp = campaignRepository.findByApplicationId(app.getId());
        Campaign campaign = existingCamp.orElseGet(() -> new Campaign(app, app.getAmountRequired()));
        campaign.setStatus("ACTIVE");
        campaignRepository.save(campaign);

        auditLogService.logAction(admin.getEmail(), admin.getRole().name(), "APPROVED_APPLICATION", "MedicalApplication", app.getCaseNumber(), "127.0.0.1", "Admin approved application and published campaign!");

        return ResponseEntity.ok(new ApiResponse(true, "Application APPROVED and Campaign Published!", campaign));
    }

    @PostMapping("/reject/{applicationId}")
    public ResponseEntity<ApiResponse> rejectApplication(
            @PathVariable Long applicationId,
            @RequestParam(required = false, defaultValue = "Application requirements not fulfilled") String reason,
            Authentication authentication) {

        User admin = userRepository.findByEmail(authentication.getName()).orElseThrow();
        MedicalApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found!"));

        app.setStatus(ApplicationStatus.REJECTED);
        applicationRepository.save(app);

        auditLogService.logAction(admin.getEmail(), admin.getRole().name(), "REJECTED_APPLICATION", "MedicalApplication", app.getCaseNumber(), "127.0.0.1", "Admin rejected application: " + reason);

        return ResponseEntity.ok(new ApiResponse(true, "Application rejected", app));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse> getAuditLogs() {
        List<AuditLog> logs = auditLogService.getAllAuditLogs();
        return ResponseEntity.ok(new ApiResponse(true, "Audit logs fetched", logs));
    }
}
