package com.carebridge.repository;

import com.carebridge.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalApplicationRepository extends JpaRepository<MedicalApplication, Long> {
    Optional<MedicalApplication> findByCaseNumber(String caseNumber);
    List<MedicalApplication> findByPatientId(Long patientId);
    List<MedicalApplication> findByHospitalId(Long hospitalId);
    List<MedicalApplication> findByDoctorId(Long doctorId);
    List<MedicalApplication> findByStatus(ApplicationStatus status);
    List<MedicalApplication> findByStatusIn(List<ApplicationStatus> statuses);
    long countByStatus(ApplicationStatus status);
}
