package com.campusconnect.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AnnouncementResponse {

    private Long id;
    private String title;
    private String body;
    private boolean pinned;
    private LocalDateTime createdAt;
    private String authorName;
    private Long universityId;
    private String universityName;
}
