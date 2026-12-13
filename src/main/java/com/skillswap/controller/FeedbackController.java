package com.skillswap.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entity.Feedback;
import com.skillswap.service.FeedbackService;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // 1. Submit rating & feedback
    // POST http://localhost:8081/api/feedback
    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, Object> body, Authentication authentication) {
        try {
            if (body.get("mentorId") == null || body.get("rating") == null) {
                return new ResponseEntity<>("mentorId and rating are required", HttpStatus.BAD_REQUEST);
            }

            Long mentorId = Long.valueOf(body.get("mentorId").toString());
            int rating = Integer.parseInt(body.get("rating").toString());
            Long learningRequestId = body.get("learningRequestId") != null
                    ? Long.valueOf(body.get("learningRequestId").toString())
                    : null;
            String comment = body.get("comment") != null ? body.get("comment").toString() : "";

            Feedback saved = feedbackService.submitFeedback(
                    authentication.getName(), mentorId, learningRequestId, rating, comment);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. View ratings & average score of a mentor/student
    // GET http://localhost:8081/api/feedback/mentor/{mentorId}
    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<?> getMentorRatings(@PathVariable Long mentorId) {
        return ResponseEntity.ok(feedbackService.getMentorRatingSummary(mentorId));
    }

    // 3. View feedbacks given by logged-in student
    // GET http://localhost:8081/api/feedback/my
    @GetMapping("/my")
    public ResponseEntity<List<Feedback>> getMyFeedbacks(Authentication authentication) {
        return ResponseEntity.ok(feedbackService.getMyGivenFeedbacks(authentication.getName()));
    }
}