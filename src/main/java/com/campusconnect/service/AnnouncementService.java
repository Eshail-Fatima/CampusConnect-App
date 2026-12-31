package com.campusconnect.service;

import com.campusconnect.dto.AnnouncementResponse;
import com.campusconnect.dto.CreateAnnouncementRequest;
import com.campusconnect.entity.Announcement;
import com.campusconnect.entity.User;
import com.campusconnect.repository.AnnouncementRepository;
import com.campusconnect.security.CurrentUserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> list(String search) {
        User user = currentUserService.get();
        if (user.getUniversity() == null) {
            return List.of();
        }
        Long universityId = user.getUniversity().getId();
        List<Announcement> announcements = search == null || search.isBlank()
                ? announcementRepository.findForUniversity(universityId)
                : announcementRepository.searchForUniversity(universityId, likePattern(search));
        return announcements.stream().map(this::toResponse).toList();
    }

    @Transactional
    public AnnouncementResponse create(CreateAnnouncementRequest request) {
        User author = currentUserService.get();
        if (author.getUniversity() == null) {
            throw new InvalidRequestException("Set your university before posting an announcement");
        }
        Announcement announcement = announcementRepository.save(Announcement.builder()
                .title(request.getTitle().trim())
                .body(request.getBody().trim())
                .pinned(request.isPinned())
                .author(author)
                .university(author.getUniversity())
                .build());
        return toResponse(announcement);
    }

    private AnnouncementResponse toResponse(Announcement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getBody(),
                announcement.isPinned(),
                announcement.getCreatedAt(),
                announcement.getAuthor().getFullName(),
                announcement.getUniversity().getId(),
                announcement.getUniversity().getName());
    }

    private String likePattern(String search) {
        String cleaned = search.trim().toLowerCase()
                .replace("\\", "")
                .replace("%", "")
                .replace("_", "");
        return "%" + cleaned + "%";
    }
}
