package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.service.AuditLogService;
import com.carebridge.util.CaseIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/donate")
    public ResponseEntity<ApiResponse> processDonation(@RequestBody DonationRequest request, Authentication authentication) {
        Campaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found!"));

        if (!"ACTIVE".equalsIgnoreCase(campaign.getStatus())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Campaign is not active for fundraising!"));
        }

        User donorUser = null;
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            donorUser = userRepository.findByEmail(authentication.getName()).orElse(null);
        }

        Donation donation = new Donation();
        donation.setDonationNumber(CaseIdGenerator.generateDonationNumber());
        donation.setTransactionId(CaseIdGenerator.generateTransactionId());
        donation.setCampaign(campaign);
        donation.setDonor(donorUser);
        donation.setAmount(request.getAmount());
        donation.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "MOCK_UPI");
        donation.setPaymentStatus("SUCCESS");
        donation.setAnonymous(request.isAnonymous());

        donationRepository.save(donation);

        // Update campaign progress
        BigDecimal newCollected = campaign.getCollectedAmount().add(request.getAmount());
        campaign.setCollectedAmount(newCollected);
        campaign.setDonorCount(campaign.getDonorCount() + 1);

        if (newCollected.compareTo(campaign.getRequiredAmount()) >= 0) {
            campaign.setStatus("COMPLETED");
        }

        campaignRepository.save(campaign);

        String donorIdentifier = donorUser != null ? donorUser.getEmail() : (request.getDonorEmail() != null ? request.getDonorEmail() : "Anonymous");
        auditLogService.logAction(donorIdentifier, "DONOR", "DONATION_SUCCESS", "Donation", donation.getDonationNumber(), "127.0.0.1", "Donation amount Rs. " + request.getAmount() + " for campaign " + campaign.getApplication().getCaseNumber());

        return ResponseEntity.ok(new ApiResponse(true, "Thank you! Donation of Rs. " + request.getAmount() + " processed successfully!", donation));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse> getMyDonations(Authentication authentication) {
        User donor = userRepository.findByEmail(authentication.getName()).orElseThrow();
        List<Donation> list = donationRepository.findByDonorId(donor.getId());
        return ResponseEntity.ok(new ApiResponse(true, "Donation history fetched", list));
    }

    @GetMapping("/public-receipt/{transactionId}")
    public ResponseEntity<ApiResponse> getReceiptByTransaction(@PathVariable String transactionId) {
        Donation donation = donationRepository.findByTransactionId(transactionId)
                .or(() -> donationRepository.findByDonationNumber(transactionId))
                .orElseThrow(() -> new IllegalArgumentException("Transaction/Donation receipt not found!"));

        return ResponseEntity.ok(new ApiResponse(true, "Receipt details fetched", donation));
    }
}
