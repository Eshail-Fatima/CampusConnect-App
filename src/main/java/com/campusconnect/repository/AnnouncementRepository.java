package com.campusconnect.repository;

import com.campusconnect.entity.Announcement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("""
            SELECT a FROM Announcement a
            JOIN FETCH a.author
            JOIN FETCH a.university
            WHERE a.university.id = :universityId
            ORDER BY a.pinned DESC, a.createdAt DESC
            """)
    List<Announcement> findForUniversity(@Param("universityId") Long universityId);

    @Query("""
            SELECT a FROM Announcement a
            JOIN FETCH a.author
            JOIN FETCH a.university
            WHERE a.university.id = :universityId
              AND (LOWER(a.title) LIKE :pattern OR LOWER(a.body) LIKE :pattern)
            ORDER BY a.pinned DESC, a.createdAt DESC
            """)
    List<Announcement> searchForUniversity(
            @Param("universityId") Long universityId,
            @Param("pattern") String pattern);
}
