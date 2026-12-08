package com.hospital.app.repository;

import com.hospital.app.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    Optional<Prescription> findByIdAndMedicalRecord_Patient_Id(UUID id, UUID patientId);
    Optional<Prescription> findByIdAndMedicalRecord_Doctor_Id(UUID id, UUID doctorId);
    Optional<Prescription> findByMedicalRecord_Id(UUID medicalRecordId);
}