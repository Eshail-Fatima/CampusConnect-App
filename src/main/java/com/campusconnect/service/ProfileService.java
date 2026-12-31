package com.campusconnect.service;

import com.campusconnect.dto.ProfileResponse;
import com.campusconnect.dto.UpdateProfileRequest;
import com.campusconnect.entity.University;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UniversityRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final UniversityRepository universityRepository;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        return toResponse(currentUserService.get());
    }

    @Transactional
    public ProfileResponse updateProfile(UpdateProfileRequest request) {
        User user = currentUserService.get();
        if (request.getUniversityId() != null) {
            University university = universityRepository.findById(request.getUniversityId())
                    .orElseThrow(() -> new InvalidRequestException("University not found"));
            user.setUniversity(university);
        }
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getCampus() != null) {
            user.setCampus(blankToNull(request.getCampus()));
        }
        if (request.getDepartment() != null) {
            user.setDepartment(blankToNull(request.getDepartment()));
        }
        if (request.getSemester() != null) {
            user.setSemester(request.getSemester());
        }
        return toResponse(userRepository.save(user));
    }

    private ProfileResponse toResponse(User user) {
        University university = user.getUniversity();
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                university == null ? null : university.getId(),
                university == null ? null : university.getName(),
                user.getCampus(),
                user.getDepartment(),
                user.getSemester(),
                user.getCreatedAt());
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
