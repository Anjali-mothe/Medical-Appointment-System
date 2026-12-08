package com.hospital.app.repository;

import com.hospital.app.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {
    List<MedicalRecord> findByPatient_IdOrderByCreatedAtDesc(UUID patientId);
    List<MedicalRecord> findByDoctor_IdOrderByCreatedAtDesc(UUID doctorId);
    Optional<MedicalRecord> findByIdAndPatient_Id(UUID id, UUID patientId);
    Optional<MedicalRecord> findByIdAndDoctor_Id(UUID id, UUID doctorId);
    boolean existsByAppointment_Id(UUID appointmentId);
}