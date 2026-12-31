package com.campusconnect.dto;

import com.campusconnect.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterResponse {

    private String fullName;
    private String email;
    private Role role;
}
