package com.campusconnect.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    private Long universityId;

    @Size(max = 100, message = "Name must be at most 100 characters")
    private String fullName;

    @Size(max = 255, message = "Campus must be at most 255 characters")
    private String campus;

    @Size(max = 255, message = "Department must be at most 255 characters")
    private String department;

    @Min(value = 1, message = "Semester must be at least 1")
    @Max(value = 20, message = "Semester must be at most 20")
    private Integer semester;
}
