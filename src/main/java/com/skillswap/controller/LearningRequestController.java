package com.skillswap.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entity.LearningRequest;
import com.skillswap.service.LearningRequestService;

@RestController
@RequestMapping("/api/requests")
public class LearningRequestController {

    private final LearningRequestService learningRequestService;

    public LearningRequestController(LearningRequestService learningRequestService) {
        this.learningRequestService = learningRequestService;
    }

    // 1. Send learning request
    // POST http://localhost:8081/api/requests/send
    @PostMapping("/send")
    public ResponseEntity<?> sendRequest(@RequestBody Map<String, Object> body, Authentication authentication) {
        try {
            if (body.get("receiverId") == null || body.get("skillName") == null) {
                return new ResponseEntity<>("receiverId and skillName are required", HttpStatus.BAD_REQUEST);
            }

            Long receiverId = Long.valueOf(body.get("receiverId").toString());
            String skillName = body.get("skillName").toString();
            String message = body.get("message") != null ? body.get("message").toString() : "";

            LearningRequest saved = learningRequestService.sendRequest(
                    authentication.getName(), receiverId, skillName, message);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Accept request
    // PUT http://localhost:8081/api/requests/{id}/accept
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptRequest(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(learningRequestService.acceptRequest(id, authentication.getName()));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 3. Reject request
    // PUT http://localhost:8081/api/requests/{id}/reject
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(learningRequestService.rejectRequest(id, authentication.getName()));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 4. Mark exchange as completed
    // PUT http://localhost:8081/api/requests/{id}/complete
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeRequest(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(learningRequestService.completeRequest(id, authentication.getName()));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 5. View pending requests received
    // GET http://localhost:8081/api/requests/pending
    @GetMapping("/pending")
    public ResponseEntity<List<LearningRequest>> getPendingRequests(Authentication authentication) {
        return ResponseEntity.ok(learningRequestService.getPendingRequests(authentication.getName()));
    }

    // 6. View completed learning exchanges
    // GET http://localhost:8081/api/requests/completed
    @GetMapping("/completed")
    public ResponseEntity<List<LearningRequest>> getCompletedExchanges(Authentication authentication) {
        return ResponseEntity.ok(learningRequestService.getCompletedExchanges(authentication.getName()));
    }

    // 7. View sent requests
    // GET http://localhost:8081/api/requests/sent
    @GetMapping("/sent")
    public ResponseEntity<List<LearningRequest>> getSentRequests(Authentication authentication) {
        return ResponseEntity.ok(learningRequestService.getSentRequests(authentication.getName()));
    }

    // 8. View all received requests
    // GET http://localhost:8081/api/requests/received
    @GetMapping("/received")
    public ResponseEntity<List<LearningRequest>> getReceivedRequests(Authentication authentication) {
        return ResponseEntity.ok(learningRequestService.getReceivedRequests(authentication.getName()));
    }
}