package com.campusconnect.dto;

import com.campusconnect.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String fullName;
    private Role role;
}
