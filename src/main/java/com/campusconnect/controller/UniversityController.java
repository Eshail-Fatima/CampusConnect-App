package com.campusconnect.controller;

import com.campusconnect.config.OpenApiConfig;
import com.campusconnect.dto.UniversityResponse;
import com.campusconnect.service.UniversityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/universities")
@RequiredArgsConstructor
@Tag(name = "Universities", description = "Universities a user can join")
public class UniversityController {

    private final UniversityService universityService;

    @GetMapping
    @Operation(summary = "List all universities")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public List<UniversityResponse> list() {
        return universityService.list();
    }
}
