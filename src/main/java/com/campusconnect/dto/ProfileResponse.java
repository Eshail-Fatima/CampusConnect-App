package com.campusconnect.dto;

import com.campusconnect.entity.Role;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private Long universityId;
    private String universityName;
    private String campus;
    private String department;
    private Integer semester;
    private LocalDateTime createdAt;
}
