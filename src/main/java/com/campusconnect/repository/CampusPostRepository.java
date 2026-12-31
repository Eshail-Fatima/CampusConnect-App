package com.campusconnect.repository;

import com.campusconnect.entity.CampusPost;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampusPostRepository extends JpaRepository<CampusPost, Long> {
}
