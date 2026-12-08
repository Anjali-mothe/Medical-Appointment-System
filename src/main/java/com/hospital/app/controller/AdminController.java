package com.hospital.app.controller;

import com.hospital.app.dto.ApiDtos;
import com.hospital.app.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/doctors")
    public ApiDtos.DoctorView createDoctor(@Valid @RequestBody ApiDtos.DoctorCreateRequest request) {
        return adminService.createDoctor(request);
    }

    @GetMapping("/users")
    public List<ApiDtos.UserAdminView> getUsers() {
        return adminService.getUsers();
    }

    @PatchMapping("/users/{userId}/enabled")
    public ApiDtos.UserAdminView setUserEnabled(
            @AuthenticationPrincipal UserDetails admin,
            @PathVariable UUID userId,
            @Valid @RequestBody ApiDtos.UserEnabledRequest request) {
        return adminService.setUserEnabled(admin.getUsername(), userId, request.enabled());
    }
}