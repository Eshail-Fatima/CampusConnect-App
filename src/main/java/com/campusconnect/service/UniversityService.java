package com.campusconnect.service;

import com.campusconnect.dto.UniversityResponse;
import com.campusconnect.repository.UniversityRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UniversityService {

    private final UniversityRepository universityRepository;

    @Transactional(readOnly = true)
    public List<UniversityResponse> list() {
        return universityRepository.findAllByOrderByNameAsc().stream()
                .map(university -> new UniversityResponse(university.getId(), university.getName()))
                .toList();
    }
}
