package com.skillswap.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Jo student rating/feedback de raha hai
    @ManyToOne
    @JoinColumn(name = "reviewer_id", nullable = false)
    private student reviewer;

    // Jis student/mentor ko rating mil rahi hai
    @ManyToOne
    @JoinColumn(name = "mentor_id", nullable = false)
    private student mentor;

    // Kis learning session/request ke liye feedback hai (optional)
    @ManyToOne
    @JoinColumn(name = "learning_request_id")
    private LearningRequest learningRequest;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot be more than 5")
    @Column(nullable = false)
    private int rating;

    @Column(length = 500)
    private String comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Feedback() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public student getReviewer() {
        return reviewer;
    }

    public void setReviewer(student reviewer) {
        this.reviewer = reviewer;
    }

    public student getMentor() {
        return mentor;
    }

    public void setMentor(student mentor) {
        this.mentor = mentor;
    }

    public LearningRequest getLearningRequest() {
        return learningRequest;
    }

    public void setLearningRequest(LearningRequest learningRequest) {
        this.learningRequest = learningRequest;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}