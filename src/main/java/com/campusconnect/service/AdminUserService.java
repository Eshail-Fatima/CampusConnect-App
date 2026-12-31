package com.campusconnect.service;

import com.campusconnect.dto.UpdateRoleRequest;
import com.campusconnect.dto.UserRoleResponse;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    @Transactional
    public UserRoleResponse changeRole(Long userId, UpdateRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setRole(request.getRole());
        User saved = userRepository.save(user);
        return new UserRoleResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole());
    }
}
