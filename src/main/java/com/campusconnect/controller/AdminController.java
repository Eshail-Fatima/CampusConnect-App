package com.campusconnect.controller;

import com.campusconnect.config.OpenApiConfig;
import com.campusconnect.dto.UpdateRoleRequest;
import com.campusconnect.dto.UserRoleResponse;
import com.campusconnect.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Account administration")
public class AdminController {

    private final AdminUserService adminUserService;

    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change a user's role")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public UserRoleResponse changeRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        return adminUserService.changeRole(id, request);
    }
}
