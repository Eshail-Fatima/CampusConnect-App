package com.campusconnect.config;

import com.campusconnect.entity.Role;
import com.campusconnect.entity.University;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UniversityRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UniversityRepository universityRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        University northbridge = saveUniversityIfMissing("University Of Engineering And Technology");
        saveUniversityIfMissing("University Of Faisalabad");

        // Default password is admin123. Change it after the first login.
        if (userRepository.findByEmail("admin@campus.com").isEmpty()) {
            userRepository.save(User.builder()
                    .fullName("System Admin")
                    .email("admin@campus.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .university(northbridge)
                    .campus("Main")
                    .department("Administration")
                    .build());
        }
    }

    private University saveUniversityIfMissing(String name) {
        return universityRepository.findByName(name)
                .orElseGet(() -> universityRepository.save(University.builder().name(name).build()));
    }
}
