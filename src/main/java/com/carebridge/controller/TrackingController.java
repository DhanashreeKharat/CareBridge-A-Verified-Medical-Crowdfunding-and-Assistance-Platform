package com.carebridge.controller;

import com.carebridge.dto.ApiResponse;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @GetMapping("/{caseNumber}")
    public ResponseEntity<ApiResponse> trackApplication(@PathVariable String caseNumber) {
        MedicalApplication app = applicationRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new IllegalArgumentException("Case ID not found! Please check case number format (e.g., MED-2026-IN-000124)"));

        Optional<RiskAssessment> risk = riskAssessmentRepository.findByApplicationId(app.getId());
        Optional<Campaign> campaign = campaignRepository.findByApplicationId(app.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("caseNumber", app.getCaseNumber());
        response.put("diseaseName", app.getDiseaseName());
        response.put("estimatedCost", app.getEstimatedCost());
        response.put("hospitalName", app.getHospital() != null ? app.getHospital().getName() : "Assigned Medical Board");
        response.put("status", app.getStatus().name());
        response.put("createdDate", app.getCreatedAt());

        // Multi-stage verification milestones
        Map<String, Boolean> milestones = new LinkedHashMap<>();
        milestones.put("Application Submitted", true);
        milestones.put("Identity Verified", app.getPatient().isIdentityVerified());
        milestones.put("Medical Documents Verified", app.getStatus() != ApplicationStatus.SUBMITTED && app.getStatus() != ApplicationStatus.IDENTITY_VERIFICATION_PENDING);
        milestones.put("Hospital & Doctor Verified", app.getStatus() == ApplicationStatus.UNDER_ADMIN_REVIEW || app.getStatus() == ApplicationStatus.APPROVED || app.getStatus() == ApplicationStatus.COMPLETED);
        milestones.put("Risk & Fraud Assessment Completed", risk.isPresent());
        milestones.put("Admin Approval", app.getStatus() == ApplicationStatus.APPROVED || app.getStatus() == ApplicationStatus.COMPLETED);
        milestones.put("Campaign Published", campaign.isPresent() && "ACTIVE".equals(campaign.get().getStatus()));

        response.put("milestones", milestones);
        if (campaign.isPresent()) {
            response.put("campaignId", campaign.get().getId());
            response.put("collectedAmount", campaign.get().getCollectedAmount());
            response.put("requiredAmount", campaign.get().getRequiredAmount());
        }

        return ResponseEntity.ok(new ApiResponse(true, "Tracking status fetched", response));
    }
}
