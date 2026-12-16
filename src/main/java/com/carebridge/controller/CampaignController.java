package com.carebridge.controller;

import com.carebridge.dto.ApiResponse;
import com.carebridge.entity.Campaign;
import com.carebridge.entity.TreatmentUpdate;
import com.carebridge.repository.CampaignRepository;
import com.carebridge.repository.TreatmentUpdateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private TreatmentUpdateRepository treatmentUpdateRepository;

    @GetMapping
    public ResponseEntity<ApiResponse> getVerifiedCampaigns(
            @RequestParam(required = false) String disease,
            @RequestParam(required = false) String urgency) {

        List<Campaign> campaigns = campaignRepository.findByStatus("ACTIVE").stream()
                .filter(c -> disease == null || disease.isEmpty() || c.getApplication().getDiseaseName().toLowerCase().contains(disease.toLowerCase()))
                .filter(c -> urgency == null || urgency.isEmpty() || c.getApplication().getEmergencyLevel().equalsIgnoreCase(urgency))
                .toList();

        return ResponseEntity.ok(new ApiResponse(true, "Verified campaigns list", campaigns));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getCampaignById(@PathVariable Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found!"));
        return ResponseEntity.ok(new ApiResponse(true, "Campaign detail fetched", campaign));
    }

    @GetMapping("/{id}/updates")
    public ResponseEntity<ApiResponse> getCampaignUpdates(@PathVariable Long id) {
        List<TreatmentUpdate> updates = treatmentUpdateRepository.findByCampaignIdOrderByPostedAtDesc(id);
        return ResponseEntity.ok(new ApiResponse(true, "Treatment updates fetched", updates));
    }
}
