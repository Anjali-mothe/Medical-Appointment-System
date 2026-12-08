package com.hospital.app.service;

import com.hospital.app.dto.ApiDtos;
import com.hospital.app.entity.Appointment;
import com.hospital.app.entity.DoctorAvailability;
import com.hospital.app.entity.DoctorProfile;
import com.hospital.app.entity.User;
import com.hospital.app.enums.AppointmentStatus;
import com.hospital.app.repository.AppointmentRepository;
import com.hospital.app.repository.DoctorAvailabilityRepository;
import com.hospital.app.repository.DoctorProfileRepository;
import com.hospital.app.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppointmentServiceTest {

    @Test
    void availableSlotsExcludeScheduledBookings() {
        UUID doctorId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        User doctor = new User();
        doctor.setId(doctorId);
        DoctorProfile profile = new DoctorProfile();
        profile.setId(profileId);
        profile.setUser(doctor);

        DoctorAvailability availability = new DoctorAvailability();
        availability.setDayOfWeek(LocalDate.now().plusDays(1).getDayOfWeek());
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(10, 0));
        availability.setSlotDurationMinutes(30);

        LocalDate date = LocalDate.now().plusDays(1);
        Appointment booked = new Appointment();
        booked.setStartAt(LocalDateTime.of(date, LocalTime.of(9, 0)));
        booked.setEndAt(LocalDateTime.of(date, LocalTime.of(9, 30)));

        AppointmentRepository appointments = mock(AppointmentRepository.class);
        DoctorProfileRepository profiles = mock(DoctorProfileRepository.class);
        DoctorAvailabilityRepository availabilityRepository = mock(DoctorAvailabilityRepository.class);
        UserRepository users = mock(UserRepository.class);
        when(profiles.findById(profileId)).thenReturn(Optional.of(profile));
        when(appointments.findByDoctor_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                doctorId, AppointmentStatus.SCHEDULED, date.plusDays(1).atStartOfDay(), date.atStartOfDay()))
                .thenReturn(List.of(booked));
        when(availabilityRepository.findByDoctorProfile_IdAndDayOfWeekAndEnabledTrueOrderByStartTimeAsc(
                profileId, date.getDayOfWeek())).thenReturn(List.of(availability));

        AppointmentService service = new AppointmentService(
                appointments, profiles, availabilityRepository, users);

        assertEquals(
                List.of(new ApiDtos.AppointmentSlotView(
                        LocalDateTime.of(date, LocalTime.of(9, 30)),
                        LocalDateTime.of(date, LocalTime.of(10, 0)))),
                service.getAvailableSlots(profileId, date, date));
    }

    @Test
    void availableSlotsRejectRangesOutsideTheNext31Days() {
        AppointmentService service = new AppointmentService(
                mock(AppointmentRepository.class),
                mock(DoctorProfileRepository.class),
                mock(DoctorAvailabilityRepository.class),
                mock(UserRepository.class));
        LocalDate today = LocalDate.now();

        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableSlots(UUID.randomUUID(), today, today.plusDays(31)));
    }
}
