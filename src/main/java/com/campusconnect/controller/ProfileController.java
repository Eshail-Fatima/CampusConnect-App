package com.campusconnect.controller;

import com.campusconnect.config.OpenApiConfig;
import com.campusconnect.dto.ProfileResponse;
import com.campusconnect.dto.UpdateProfileRequest;
import com.campusconnect.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "The logged-in user's profile")
public class ProfileController {

    private final ProfileService profileService;
    private final com.campusconnect.repository.UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get the logged-in user's profile")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public ProfileResponse getProfile(org.springframework.security.core.Authentication auth) {
        userRepository.touch(auth.getName(), java.time.LocalDateTime.now());
        return profileService.getProfile();
    }

    @PutMapping
    @Operation(summary = "Update university, campus, department, and semester")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public ProfileResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(request);
    }
}
