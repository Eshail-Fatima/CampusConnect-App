package com.campusconnect.dto;

import com.campusconnect.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserRoleResponse {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
}
