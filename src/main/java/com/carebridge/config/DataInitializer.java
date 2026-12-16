package com.carebridge.config;

import com.carebridge.entity.*;
import com.carebridge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MedicalApplicationRepository applicationRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            System.out.println("Seeding CareBridge database with default roles, accounts and verified demo cases...");

            // 1. Create Admin
            User admin = new User("System Admin", "admin@carebridge.gov.in", "9876543210", passwordEncoder.encode("Admin@123"), RoleName.ROLE_ADMIN);
            admin.setEmailVerified(true);
            admin.setMobileVerified(true);
            userRepository.save(admin);

            // 2. Create Super Admin
            User superAdmin = new User("Super Administrator", "superadmin@carebridge.gov.in", "9876543211", passwordEncoder.encode("Super@123"), RoleName.ROLE_SUPER_ADMIN);
            superAdmin.setEmailVerified(true);
            superAdmin.setMobileVerified(true);
            userRepository.save(superAdmin);

            // 3. Create Verification Officer
            User verifier = new User("Officer Rajesh Kumar", "verifier@carebridge.gov.in", "9876543212", passwordEncoder.encode("Verifier@123"), RoleName.ROLE_VERIFICATION_OFFICER);
            verifier.setEmailVerified(true);
            verifier.setMobileVerified(true);
            userRepository.save(verifier);

            // 4. Create Hospital & Doctor
            Hospital hospital = new Hospital("AIIMS Super Specialty Hospital", "HOSP-AIIMS-2024-09", "New Delhi", "Delhi", "contact@aiims.edu", "011-26588500");
            hospitalRepository.save(hospital);

            User doctorUser = new User("Dr. Ananya Sharma", "doctor@aiims.edu", "9876543213", passwordEncoder.encode("Doctor@123"), RoleName.ROLE_DOCTOR);
            doctorUser.setEmailVerified(true);
            doctorUser.setMobileVerified(true);
            userRepository.save(doctorUser);

            Doctor doctor = new Doctor();
            doctor.setUser(doctorUser);
            doctor.setHospital(hospital);
            doctor.setLicenseNumber("MCI-DL-2018-8874");
            doctor.setSpecialization("Oncology & Bone Marrow Transplant");
            doctorRepository.save(doctor);

            // 5. Create Patient 1 (Verified Case)
            User patientUser1 = new User("Ramesh Verma", "patient1@gmail.com", "9876543214", passwordEncoder.encode("Patient@123"), RoleName.ROLE_PATIENT);
            patientUser1.setEmailVerified(true);
            patientUser1.setMobileVerified(true);
            userRepository.save(patientUser1);

            Patient patient1 = new Patient();
            patient1.setUser(patientUser1);
            patient1.setDob(LocalDate.of(1988, 5, 14));
            patient1.setGender("MALE");
            patient1.setAddress("12/B, Green Park Extension");
            patient1.setCity("New Delhi");
            patient1.setState("Delhi");
            patient1.setCountry("India");
            patient1.setGovIdType("AADHAAR");
            patient1.setGovIdNumber("4589-1234-9981");
            patient1.setEmergencyContact("9876543299");
            patient1.setIdentityVerified(true);
            patient1.setVerifiedAt(LocalDateTime.now().minusDays(5));
            patientRepository.save(patient1);

            // 6. Create Verified Application & Campaign
            MedicalApplication app1 = new MedicalApplication();
            app1.setCaseNumber("MED-2026-IN-000124");
            app1.setPatient(patient1);
            app1.setHospital(hospital);
            app1.setDoctor(doctor);
            app1.setDiseaseName("Acute Myeloid Leukemia (Bone Marrow)");
            app1.setDiagnosisDetails("Stage 3 AML diagnosed via Bone Marrow Aspiration test. Urgent Allogeneic Stem Cell Transplant required within 30 days.");
            app1.setTreatmentRequired("Stem Cell Transplantation & Chemotherapy Cycle");
            app1.setTreatmentDescription("Pre-transplant conditioning followed by donor stem cell infusion and post-transplant ICU immunosuppressive therapy.");
            app1.setEstimatedCost(new BigDecimal("800000"));
            app1.setAmountAlreadyPaid(new BigDecimal("120000"));
            app1.setAmountRequired(new BigDecimal("680000"));
            app1.setInsuranceCoverage("Ayushman Bharat covered Rs. 2,00,000 max. Remaining balance un-covered.");
            app1.setFinancialSituation("Daily wage worker, single earning member in family of 5.");
            app1.setPatientStory("Ramesh is a father of two young children undergoing intensive treatment at AIIMS. The family has exhausted all savings.");
            app1.setEmergencyLevel("CRITICAL");
            app1.setExpectedTreatmentDate(LocalDate.now().plusDays(15));
            app1.setStatus(ApplicationStatus.APPROVED);
            applicationRepository.save(app1);

            // Save Risk Assessment
            RiskAssessment risk1 = new RiskAssessment();
            risk1.setApplication(app1);
            risk1.setRiskScore(12);
            risk1.setRiskLevel("LOW");
            risk1.setAiRecommendation("PROCEED_TO_HOSPITAL_VERIFICATION");
            risk1.setRiskSummary("Identity documents match, verified hospital registration, valid medical records.");
            riskAssessmentRepository.save(risk1);

            // Save Campaign
            Campaign campaign1 = new Campaign(app1, new BigDecimal("680000"));
            campaign1.setCollectedAmount(new BigDecimal("442000"));
            campaign1.setDonorCount(312);
            campaignRepository.save(campaign1);

            // 7. Create Donor Account & Sample Donations
            User donorUser = new User("Vikramaditya Rao", "donor@gmail.com", "9876543215", passwordEncoder.encode("Donor@123"), RoleName.ROLE_DONOR);
            donorUser.setEmailVerified(true);
            donorUser.setMobileVerified(true);
            userRepository.save(donorUser);

            Donation don1 = new Donation();
            don1.setDonationNumber("DON98231");
            don1.setTransactionId("TXN728192");
            don1.setCampaign(campaign1);
            don1.setDonor(donorUser);
            don1.setAmount(new BigDecimal("5000"));
            don1.setPaymentMethod("UPI");
            don1.setPaymentStatus("SUCCESS");
            don1.setAnonymous(false);
            donationRepository.save(don1);

            System.out.println("Default accounts successfully initialized!");
            System.out.println("Admin: admin@carebridge.gov.in / Admin@123");
            System.out.println("Doctor: doctor@aiims.edu / Doctor@123");
            System.out.println("Verifier: verifier@carebridge.gov.in / Verifier@123");
            System.out.println("Patient: patient1@gmail.com / Patient@123");
            System.out.println("Donor: donor@gmail.com / Donor@123");
        }
    }
}
