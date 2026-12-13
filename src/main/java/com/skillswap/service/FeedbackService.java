package com.skillswap.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.skillswap.entity.Feedback;
import com.skillswap.entity.LearningRequest;
import com.skillswap.entity.student;
import com.skillswap.repository.FeedbackRepository;
import com.skillswap.repository.LearningRequestRepository;
import com.skillswap.repository.StudentRepository;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final StudentRepository studentRepository;
    private final LearningRequestRepository learningRequestRepository;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           StudentRepository studentRepository,
                           LearningRequestRepository learningRequestRepository) {
        this.feedbackRepository = feedbackRepository;
        this.studentRepository = studentRepository;
        this.learningRequestRepository = learningRequestRepository;
    }

    // 1. Rating aur feedback submit karna
    public Feedback submitFeedback(String reviewerEmail, Long mentorId, Long learningRequestId,
                                   int rating, String comment) {
        student reviewer = studentRepository.findByEmail(reviewerEmail)
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        student mentor = studentRepository.findById(mentorId)
                .orElseThrow(() -> new RuntimeException("Mentor not found with id: " + mentorId));

        if (reviewer.getId().equals(mentor.getId())) {
            throw new RuntimeException("You cannot rate yourself");
        }

        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        Feedback feedback = new Feedback();
        feedback.setReviewer(reviewer);
        feedback.setMentor(mentor);
        feedback.setRating(rating);
        feedback.setComment(comment);

        if (learningRequestId != null) {
            LearningRequest request = learningRequestRepository.findById(learningRequestId)
                    .orElseThrow(() -> new RuntimeException("Learning request not found with id: " + learningRequestId));
            feedback.setLearningRequest(request);
        }

        return feedbackRepository.save(feedback);
    }

    // 2. Kisi mentor/student ke saare feedbacks dekhna
    public List<Feedback> getFeedbacksForMentor(Long mentorId) {
        return feedbackRepository.findByMentorId(mentorId);
    }

    // 3. Kisi mentor ki average rating + total reviews + feedbacks dekhna
    public Map<String, Object> getMentorRatingSummary(Long mentorId) {
        List<Feedback> feedbacks = feedbackRepository.findByMentorId(mentorId);
        Double avg = feedbackRepository.getAverageRatingByMentorId(mentorId);

        double roundedAvg = (avg != null) ? Math.round(avg * 10.0) / 10.0 : 0.0;

        Map<String, Object> summary = new HashMap<>();
        summary.put("mentorId", mentorId);
        summary.put("averageRating", roundedAvg);
        summary.put("totalReviews", feedbacks.size());
        summary.put("feedbacks", feedbacks);
        return summary;
    }

    // 4. Logged-in student ne jo feedbacks diye hain
    public List<Feedback> getMyGivenFeedbacks(String reviewerEmail) {
        student reviewer = studentRepository.findByEmail(reviewerEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return feedbackRepository.findByReviewerId(reviewer.getId());
    }
}