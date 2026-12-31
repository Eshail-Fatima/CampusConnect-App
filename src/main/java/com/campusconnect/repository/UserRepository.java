package com.campusconnect.repository;

import com.campusconnect.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query("update User u set u.lastActiveAt = ?2 where u.email = ?1")
    void touch(String email, java.time.LocalDateTime now);
}
