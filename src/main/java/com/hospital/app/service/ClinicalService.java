package com.hospital.app.service;

import com.hospital.app.dto.ApiDtos;
import com.hospital.app.entity.Appointment;
import com.hospital.app.entity.MedicalRecord;
import com.hospital.app.entity.Prescription;
import com.hospital.app.entity.PrescriptionMedication;
import com.hospital.app.entity.User;
import com.hospital.app.enums.AppointmentStatus;
import com.hospital.app.enums.Role;
import com.hospital.app.repository.AppointmentRepository;
import com.hospital.app.repository.MedicalRecordRepository;
import com.hospital.app.repository.PrescriptionRepository;
import com.hospital.app.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClinicalService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;

    public ClinicalService(
            UserRepository userRepository,
            AppointmentRepository appointmentRepository,
            MedicalRecordRepository medicalRecordRepository,
            PrescriptionRepository prescriptionRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Transactional
    public ApiDtos.MedicalRecordView completeConsultation(
            String email, UUID appointmentId, ApiDtos.ConsultationRequest request) {
        User doctor = requireUser(email, Role.DOCTOR);
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .filter(item -> item.getDoctor().getId().equals(doctor.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new IllegalArgumentException("Only scheduled appointments can be completed");
        }
        if (appointment.getStartAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A consultation cannot be completed before its appointment time");
        }
        if (medicalRecordRepository.existsByAppointment_Id(appointmentId)) {
            throw new IllegalArgumentException("A medical record already exists for this appointment");
        }

        MedicalRecord record = new MedicalRecord();
        record.setAppointment(appointment);
        record.setPatient(appointment.getPatient());
        record.setDoctor(doctor);
        record.setDiagnosis(request.diagnosis().trim());
        record.setNotes(trimToNull(request.notes()));
        record.setReportReference(trimToNull(request.reportReference()));
        record = medicalRecordRepository.save(record);

        boolean hasPrescription = (request.medications() != null && !request.medications().isEmpty())
                || (request.prescriptionInstructions() != null && !request.prescriptionInstructions().isBlank());
        if (hasPrescription) {
            Prescription prescription = new Prescription();
            prescription.setMedicalRecord(record);
            prescription.setInstructions(trimToNull(request.prescriptionInstructions()));
            if (request.medications() != null) {
                for (ApiDtos.MedicationRequest medicationRequest : request.medications()) {
                    PrescriptionMedication medication = new PrescriptionMedication();
                    medication.setPrescription(prescription);
                    medication.setMedicationName(medicationRequest.medicationName().trim());
                    medication.setDosage(medicationRequest.dosage().trim());
                    medication.setFrequency(medicationRequest.frequency().trim());
                    medication.setDuration(medicationRequest.duration().trim());
                    medication.setInstructions(trimToNull(medicationRequest.instructions()));
                    prescription.getMedications().add(medication);
                }
            }
            prescriptionRepository.save(prescription);
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setUpdatedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
        return toView(record);
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.MedicalRecordView> getPatientRecords(String email) {
        User patient = requireUser(email, Role.PATIENT);
        return medicalRecordRepository.findByPatient_IdOrderByCreatedAtDesc(patient.getId())
                .stream().map(this::toView).toList();
    }

    @Transactional(readOnly = true)
    public ApiDtos.MedicalRecordView getPatientRecord(String email, UUID recordId) {
        User patient = requireUser(email, Role.PATIENT);
        MedicalRecord record = medicalRecordRepository.findByIdAndPatient_Id(recordId, patient.getId())
                .orElseThrow(() -> new IllegalArgumentException("Medical record not found"));
        return toView(record);
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.MedicalRecordView> getDoctorRecords(String email) {
        User doctor = requireUser(email, Role.DOCTOR);
        return medicalRecordRepository.findByDoctor_IdOrderByCreatedAtDesc(doctor.getId())
                .stream().map(this::toView).toList();
    }

    @Transactional(readOnly = true)
    public List<ApiDtos.MedicalRecordView> getPatientRecordsForDoctor(String email, UUID patientId) {
        User doctor = requireUser(email, Role.DOCTOR);
        boolean hasCareRelationship = appointmentRepository.existsByDoctor_IdAndPatient_IdAndStatusIn(
                doctor.getId(), patientId, List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.COMPLETED));
        if (!hasCareRelationship) {
            throw new IllegalArgumentException("Patient not found");
        }
        return medicalRecordRepository.findByPatient_IdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toView).toList();
    }

    private ApiDtos.MedicalRecordView toView(MedicalRecord record) {
        ApiDtos.PrescriptionView prescriptionView = prescriptionRepository.findByMedicalRecord_Id(record.getId())
                .map(prescription -> new ApiDtos.PrescriptionView(prescription.getId(),
                        prescription.getInstructions(), prescription.getIssuedAt(),
                        prescription.getMedications().stream()
                                .map(medication -> new ApiDtos.MedicationView(medication.getId(),
                                        medication.getMedicationName(), medication.getDosage(),
                                        medication.getFrequency(), medication.getDuration(),
                                        medication.getInstructions()))
                                .toList()))
                .orElse(null);
        Appointment appointment = record.getAppointment();
        return new ApiDtos.MedicalRecordView(record.getId(), appointment.getId(),
                record.getPatient().getId(), record.getPatient().getFullName(),
                record.getDoctor().getId(), record.getDoctor().getFullName(), record.getDiagnosis(),
                record.getNotes(), record.getReportReference(), record.getCreatedAt(), prescriptionView);
    }

    private User requireUser(String email, Role role) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getRole() != role) {
            throw new IllegalArgumentException("This operation is not available for your account");
        }
        return user;
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}