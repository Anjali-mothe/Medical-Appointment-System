package com.hospital.app.repository;

import com.hospital.app.entity.Appointment;
import com.hospital.app.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    boolean existsByDoctor_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
            UUID doctorId, AppointmentStatus status, LocalDateTime endAt, LocalDateTime startAt);
        boolean existsByDoctor_IdAndStatusAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
            UUID doctorId, AppointmentStatus status, LocalDateTime endAt, LocalDateTime startAt, UUID excludedId);
    List<Appointment> findByPatient_IdOrderByStartAtDesc(UUID patientId);
    List<Appointment> findByDoctor_IdOrderByStartAtDesc(UUID doctorId);
}