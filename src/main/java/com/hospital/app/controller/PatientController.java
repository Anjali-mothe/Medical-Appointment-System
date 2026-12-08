package com.hospital.app.controller;

import com.hospital.app.dto.ApiDtos;
import com.hospital.app.service.AppointmentService;
import com.hospital.app.service.ClinicalService;
import com.hospital.app.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients/me")
public class PatientController {

    private final ProfileService profileService;
    private final ClinicalService clinicalService;
    private final AppointmentService appointmentService;

    public PatientController(
            ProfileService profileService,
            ClinicalService clinicalService,
            AppointmentService appointmentService) {
        this.profileService = profileService;
        this.clinicalService = clinicalService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/appointments")
    public List<ApiDtos.AppointmentView> getAppointments(@AuthenticationPrincipal UserDetails user) {
        return appointmentService.getPatientAppointments(user.getUsername());
    }

    @GetMapping("/profile")
    public ApiDtos.PatientProfileView getProfile(@AuthenticationPrincipal UserDetails user) {
        return profileService.getPatientProfile(user.getUsername());
    }

    @PutMapping("/profile")
    public ApiDtos.PatientProfileView saveProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ApiDtos.PatientProfileRequest request) {
        return profileService.savePatientProfile(user.getUsername(), request);
    }

    @GetMapping("/records")
    public List<ApiDtos.MedicalRecordView> getRecords(@AuthenticationPrincipal UserDetails user) {
        return clinicalService.getPatientRecords(user.getUsername());
    }

    @GetMapping("/records/{recordId}")
    public ApiDtos.MedicalRecordView getRecord(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID recordId) {
        return clinicalService.getPatientRecord(user.getUsername(), recordId);
    }
}