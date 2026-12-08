package com.hospital.app.controller;

import com.hospital.app.dto.ApiDtos;
import com.hospital.app.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ApiDtos.AppointmentView book(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ApiDtos.AppointmentRequest request) {
        return appointmentService.book(user.getUsername(), request);
    }

    @PatchMapping("/{appointmentId}")
    public ApiDtos.AppointmentView reschedule(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID appointmentId,
            @Valid @RequestBody ApiDtos.RescheduleRequest request) {
        return appointmentService.reschedule(user.getUsername(), appointmentId, request);
    }

    @PostMapping("/{appointmentId}/cancel")
    public ApiDtos.AppointmentView cancel(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID appointmentId) {
        return appointmentService.cancel(user.getUsername(), appointmentId);
    }
}