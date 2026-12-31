package com.campusconnect.controller;

import com.campusconnect.config.OpenApiConfig;
import com.campusconnect.dto.AnnouncementResponse;
import com.campusconnect.dto.CreateAnnouncementRequest;
import com.campusconnect.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@Tag(name = "Announcements", description = "Announcements for the logged-in user's university")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    @Operation(summary = "List announcements for your university, pinned first")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public List<AnnouncementResponse> list(
            @Parameter(description = "Matches title or body")
            @RequestParam(required = false) String search) {
        return announcementService.list(search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PUBLISHER', 'ADMIN')")
    @Operation(summary = "Create an announcement for your university")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public AnnouncementResponse create(@Valid @RequestBody CreateAnnouncementRequest request) {
        return announcementService.create(request);
    }
}
