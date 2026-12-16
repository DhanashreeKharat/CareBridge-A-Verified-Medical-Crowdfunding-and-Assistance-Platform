package com.carebridge.service;

import com.carebridge.entity.*;
import com.carebridge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class FraudDetectionService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private MedicalDocumentRepository documentRepository;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Value("${carebridge.ai.fraud-service-url}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public RiskAssessment evaluateApplicationRisk(MedicalApplication app) {
        Patient patient = app.getPatient();
        User user = patient.getUser();

        // 1. Rule-Based Checks
        boolean duplicateGovId = false;
        if (patient.getGovIdNumber() != null) {
            List<Patient> matches = patientRepository.findAll().stream()
                    .filter(p -> !p.getId().equals(patient.getId()) && p.getGovIdNumber() != null && p.getGovIdNumber().equalsIgnoreCase(patient.getGovIdNumber()))
                    .toList();
            if (!matches.isEmpty()) duplicateGovId = true;
        }

        boolean duplicateEmailMobile = false;
        List<User> matchingUsers = userRepositoryWithSameMobileOrEmail(user.getEmail(), user.getMobile(), user.getId());
        if (!matchingUsers.isEmpty()) duplicateEmailMobile = true;

        List<MedicalApplication> patientPreviousApps = applicationRepository.findByPatientId(patient.getId());
        long rejectionCount = patientPreviousApps.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();
        boolean previousRejection = rejectionCount > 0;

        List<MedicalDocument> docs = documentRepository.findByApplicationId(app.getId());
        boolean insufficientDocs = docs.size() < 2;

        long accountAgeDays = ChronoUnit.DAYS.between(user.getCreatedAt(), LocalDateTime.now());

        // 2. Prepare payload for Python AI Fraud Microservice
        Map<String, Object> payload = new HashMap<>();
        payload.put("applicationId", app.getCaseNumber());
        payload.put("claimedCost", app.getEstimatedCost() != null ? app.getEstimatedCost().doubleValue() : 0);
        payload.put("amountAlreadyPaid", app.getAmountAlreadyPaid() != null ? app.getAmountAlreadyPaid().doubleValue() : 0);
        payload.put("rejectionHistoryCount", rejectionCount);
        payload.put("duplicateIdFlag", duplicateGovId ? 1 : 0);
        payload.put("duplicateEmailFlag", duplicateEmailMobile ? 1 : 0);
        payload.put("suspiciousIpFlag", 0);
        payload.put("accountAgeDays", accountAgeDays);
        payload.put("documentCount", docs.size());

        int riskScore = 15;
        String riskLevel = "LOW";
        String recommendation = "PROCEED_TO_HOSPITAL_VERIFICATION";
        List<String> riskFactors = new ArrayList<>();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(aiServiceUrl, entity, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map body = response.getBody();
                riskScore = (Integer) body.getOrDefault("riskScore", 20);
                riskLevel = (String) body.getOrDefault("riskLevel", "LOW");
                recommendation = (String) body.getOrDefault("recommendation", "PROCEED_TO_HOSPITAL_VERIFICATION");
                riskFactors = (List<String>) body.getOrDefault("detectedRiskFactors", new ArrayList<>());
            }
        } catch (Exception e) {
            System.err.println("Python AI Service unavailable at " + aiServiceUrl + ". Using internal Java rule engine. Cause: " + e.getMessage());

            // Fallback internal calculation
            int score = 10;
            if (duplicateGovId) { score += 40; riskFactors.add("Duplicate Government ID across profiles"); }
            if (duplicateEmailMobile) { score += 20; riskFactors.add("Duplicate mobile or email associated"); }
            if (previousRejection) { score += 25; riskFactors.add("Patient has previous application rejection history"); }
            if (insufficientDocs) { score += 20; riskFactors.add("Uploaded medical documents below minimum threshold"); }

            riskScore = Math.min(score, 99);
            if (riskScore >= 75) { riskLevel = "HIGH"; recommendation = "MANUAL_REVIEW_REQUIRED"; }
            else if (riskScore >= 45) { riskLevel = "MEDIUM"; recommendation = "ADDITIONAL_DOCUMENTS_REQUIRED"; }
            else { riskLevel = "LOW"; recommendation = "PROCEED_TO_HOSPITAL_VERIFICATION"; }
        }

        // Save Assessment Record
        Optional<RiskAssessment> existing = riskAssessmentRepository.findByApplicationId(app.getId());
        RiskAssessment assessment = existing.orElseGet(RiskAssessment::new);
        assessment.setApplication(app);
        assessment.setRiskScore(riskScore);
        assessment.setRiskLevel(riskLevel);
        assessment.setDuplicateGovId(duplicateGovId);
        assessment.setDuplicateEmailMobile(duplicateEmailMobile);
        assessment.setPreviousRejection(previousRejection);
        assessment.setInsufficientDocs(insufficientDocs);
        assessment.setAiRecommendation(recommendation);
        assessment.setRiskSummary(String.join("; ", riskFactors));

        return riskAssessmentRepository.save(assessment);
    }

    private List<User> userRepositoryWithSameMobileOrEmail(String email, String mobile, Long currentUserId) {
        List<User> list = new ArrayList<>();
        patientRepository.findAll().forEach(p -> {
            User u = p.getUser();
            if (!u.getId().equals(currentUserId) && (u.getMobile().equals(mobile) || u.getEmail().equalsIgnoreCase(email))) {
                list.add(u);
            }
        });
        return list;
    }
}
