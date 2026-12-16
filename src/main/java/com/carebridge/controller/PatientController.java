package com.carebridge.controller;

import com.carebridge.dto.*;
import com.carebridge.entity.*;
import com.carebridge.repository.*;
import com.carebridge.service.*;
import com.carebridge.util.CaseIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private MedicalDocumentRepository documentRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/application")
    public ResponseEntity<ApiResponse> createApplication(@RequestBody MedicalApplicationRequest request, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        Patient patient = patientRepository.findByUserId(user.getId()).orElseGet(() -> {
            Patient p = new Patient();
            p.setUser(user);
            return patientRepository.save(p);
        });

        MedicalApplication app = new MedicalApplication();
        app.setCaseNumber(CaseIdGenerator.generateCaseNumber());
        app.setPatient(patient);
        app.setDiseaseName(request.getDiseaseName());
        app.setDiagnosisDetails(request.getDiagnosisDetails());
        app.setTreatmentRequired(request.getTreatmentRequired());
        app.setTreatmentDescription(request.getTreatmentDescription());
        app.setEstimatedCost(request.getEstimatedCost() != null ? request.getEstimatedCost() : BigDecimal.ZERO);
        app.setAmountAlreadyPaid(request.getAmountAlreadyPaid() != null ? request.getAmountAlreadyPaid() : BigDecimal.ZERO);
        
        BigDecimal amountReq = app.getEstimatedCost().subtract(app.getAmountAlreadyPaid());
        app.setAmountRequired(amountReq.compareTo(BigDecimal.ZERO) > 0 ? amountReq : BigDecimal.ZERO);
        
        app.setInsuranceCoverage(request.getInsuranceCoverage());
        app.setFinancialSituation(request.getFinancialSituation());
        app.setPatientStory(request.getPatientStory());
        app.setEmergencyLevel(request.getEmergencyLevel() != null ? request.getEmergencyLevel() : "MEDIUM");
        app.setExpectedTreatmentDate(request.getExpectedTreatmentDate());

        // Assign default hospital if registration number matches or create/find standard hospital
        if (request.getHospitalRegistrationNumber() != null) {
            hospitalRepository.findByRegistrationNumber(request.getHospitalRegistrationNumber())
                    .ifPresent(app::setHospital);
        }
        if (app.getHospital() == null) {
            List<Hospital> hospitals = hospitalRepository.findAll();
            if (!hospitals.isEmpty()) {
                app.setHospital(hospitals.get(0));
            }
        }

        app.setStatus(ApplicationStatus.SUBMITTED);
        applicationRepository.save(app);

        // Perform initial risk analysis
        fraudDetectionService.evaluateApplicationRisk(app);

        auditLogService.logAction(user.getEmail(), user.getRole().name(), "CREATE_APPLICATION", "MedicalApplication", app.getCaseNumber(), "127.0.0.1", "Patient created new assistance application");

        return ResponseEntity.ok(new ApiResponse(true, "Application submitted successfully! Case Number: " + app.getCaseNumber(), app));
    }

    @PostMapping("/application/{id}/upload-document")
    public ResponseEntity<ApiResponse> uploadDocument(
            @PathVariable Long id,
            @RequestParam("docType") String docType,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            MedicalApplication app = applicationRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found!"));

            String fileName = fileStorageService.storeFile(file, app.getCaseNumber() + "_" + docType);

            MedicalDocument doc = new MedicalDocument();
            doc.setApplication(app);
            doc.setDocumentType(docType);
            doc.setFileName(file.getOriginalFilename());
            doc.setFilePath("/uploads/" + fileName);
            doc.setMimeType(file.getContentType());
            doc.setFileSize(file.getSize());

            documentRepository.save(doc);

            // Re-assess risk score with newly uploaded document
            fraudDetectionService.evaluateApplicationRisk(app);

            return ResponseEntity.ok(new ApiResponse(true, "Medical document uploaded successfully!", doc));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse> getMyApplications(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        Patient patient = patientRepository.findByUserId(user.getId()).orElse(null);
        if (patient == null) {
            return ResponseEntity.ok(new ApiResponse(true, "No applications found", List.of()));
        }
        List<MedicalApplication> apps = applicationRepository.findByPatientId(patient.getId());
        return ResponseEntity.ok(new ApiResponse(true, "Applications fetched", apps));
    }
}
