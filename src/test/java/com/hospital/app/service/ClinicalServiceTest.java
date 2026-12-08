package com.hospital.app.service;

import com.hospital.app.entity.User;
import com.hospital.app.enums.AppointmentStatus;
import com.hospital.app.enums.Role;
import com.hospital.app.repository.AppointmentRepository;
import com.hospital.app.repository.MedicalRecordRepository;
import com.hospital.app.repository.PrescriptionRepository;
import com.hospital.app.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClinicalServiceTest {

    @Test
    void doctorCannotReadRecordsWithoutCareRelationship() {
        String email = "doctor@example.com";
        UUID patientId = UUID.randomUUID();
        User doctor = new User();
        doctor.setId(UUID.randomUUID());
        doctor.setRole(Role.DOCTOR);

        UserRepository users = mock(UserRepository.class);
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        MedicalRecordRepository records = mock(MedicalRecordRepository.class);
        PrescriptionRepository prescriptions = mock(PrescriptionRepository.class);
        when(users.findByEmail(email)).thenReturn(Optional.of(doctor));
        when(appointments.existsByDoctor_IdAndPatient_IdAndStatusIn(
                doctor.getId(), patientId, List.of(
                        AppointmentStatus.SCHEDULED,
                        AppointmentStatus.COMPLETED)))
                .thenReturn(false);

        ClinicalService service = new ClinicalService(users, appointments, records, prescriptions);

        assertThrows(IllegalArgumentException.class,
                () -> service.getPatientRecordsForDoctor(email, patientId));
        verify(records, never()).findByPatient_IdOrderByCreatedAtDesc(patientId);
    }
}
