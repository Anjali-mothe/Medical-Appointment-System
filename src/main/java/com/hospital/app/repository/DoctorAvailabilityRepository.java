package com.hospital.app.repository;

import com.hospital.app.entity.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {
    List<DoctorAvailability> findByDoctorProfile_IdAndEnabledTrueOrderByDayOfWeekAscStartTimeAsc(UUID doctorProfileId);
    List<DoctorAvailability> findByDoctorProfile_IdAndDayOfWeekAndEnabledTrueOrderByStartTimeAsc(UUID doctorProfileId, DayOfWeek dayOfWeek);
}