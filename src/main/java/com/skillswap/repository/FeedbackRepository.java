package com.skillswap.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skillswap.entity.Feedback;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // Kisi student/mentor ko mili hui saari ratings aur feedbacks
    List<Feedback> findByMentorId(Long mentorId);

    // Kisi student ne jo feedbacks diye hain
    List<Feedback> findByReviewerId(Long reviewerId);

    // Mentor ki average rating nikalne ke liye (e.g., 4.5)
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.mentor.id = :mentorId")
    Double getAverageRatingByMentorId(@Param("mentorId") Long mentorId);
}