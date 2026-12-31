package com.campusconnect.controller;

import com.campusconnect.entity.*;
import com.campusconnect.repository.*;
import com.campusconnect.security.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CampusController {
    private final CampusPostRepository posts;
    private final UserRepository users;
    private final CurrentUserService current;

    public record PostRequest(@NotBlank @Pattern(regexp = "EVENT|LOST|FOUND") String type,
            @NotBlank @Size(max = 200) String title, @Size(max = 2000) String details,
            @NotBlank @Size(max = 200) String place, @NotNull LocalDate date, LocalTime reportingTime) {}

    @GetMapping("/posts")
    public List<Map<String, Object>> list() {
        User me = current.get();
        return posts.findAll().stream().sorted(Comparator.comparing(CampusPost::getId).reversed()).map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("type", p.getType());
            m.put("title", p.getTitle());
            m.put("details", p.getDetails());
            m.put("place", p.getPlace());
            m.put("date", p.getDate().toString());
            m.put("time", p.getReportingTime() == null ? null : p.getReportingTime().toString());
            m.put("owner", p.getOwner().getFullName());
            m.put("canDelete", me.getRole() == Role.ADMIN || p.getOwner().getId().equals(me.getId()));
            return m;
        }).toList();
    }

    @PostMapping("/posts")
    public void create(@Valid @RequestBody PostRequest r) {
        User me = current.get();
        if (r.type().equals("EVENT") && me.getRole() != Role.ADMIN && me.getRole() != Role.PUBLISHER) {
            throw new AccessDeniedException("Not allowed");
        }
        CampusPost p = new CampusPost();
        p.setType(r.type());
        p.setTitle(r.title().trim());
        p.setDetails(r.details());
        p.setPlace(r.place().trim());
        p.setDate(r.date());
        p.setReportingTime(r.reportingTime());
        p.setOwner(me);
        posts.save(p);
    }

    @DeleteMapping("/posts/{id}")
    public void delete(@PathVariable Long id) {
        User me = current.get();
        posts.findById(id).ifPresent(p -> {
            if (me.getRole() != Role.ADMIN && !p.getOwner().getId().equals(me.getId())) {
                throw new AccessDeniedException("Not allowed");
            }
            posts.delete(p);
        });
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> stats() {
        List<User> all = users.findAll();
        LocalDateTime week = LocalDateTime.now().minusDays(7);
        long active = all.stream().filter(u -> u.getLastActiveAt() != null && u.getLastActiveAt().isAfter(week)).count();
        return Map.of("total", all.size(), "active", active,
                "engagement", all.isEmpty() ? 0 : Math.round(active * 100.0 / all.size()),
                "roles", all.stream().collect(Collectors.groupingBy(u -> u.getRole().name(), Collectors.counting())),
                "departments", all.stream().collect(Collectors.groupingBy(
                        u -> u.getDepartment() == null ? "Not set" : u.getDepartment(), Collectors.counting())));
    }
}
