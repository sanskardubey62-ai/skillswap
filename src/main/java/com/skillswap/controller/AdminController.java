package com.skillswap.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entity.student;
import com.skillswap.repository.FeedbackRepository;
import com.skillswap.repository.LearningRequestRepository;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.StudentRepository;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final LearningRequestRepository learningRequestRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminController(
            StudentRepository studentRepository,
            SkillRepository skillRepository,
            LearningRequestRepository learningRequestRepository,
            FeedbackRepository feedbackRepository) {
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
        this.learningRequestRepository = learningRequestRepository;
        this.feedbackRepository = feedbackRepository;
    }

    // 1. Platform Overview Stats
    // GET http://localhost:8081/api/admin/stats
    @GetMapping("/stats")
    public ResponseEntity<?> getPlatformStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalSkills", skillRepository.count());
        stats.put("totalRequests", learningRequestRepository.count());
        stats.put("totalFeedbacks", feedbackRepository.count());
        return ResponseEntity.ok(stats);
    }

    // 2. View All Students
    // GET http://localhost:8081/api/admin/students
    @GetMapping("/students")
    public ResponseEntity<List<student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    // 3. Update Student Role (STUDENT / ADMIN)
    // PUT http://localhost:8081/api/admin/students/{id}/role
    @PutMapping("/students/{id}/role")
    public ResponseEntity<?> updateStudentRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        student existing = studentRepository.findById(id).orElse(null);
        if (existing == null) {
            return new ResponseEntity<>("Student not found", HttpStatus.NOT_FOUND);
        }

        String newRole = body.get("role");
        if (newRole == null || (!newRole.equalsIgnoreCase("STUDENT") && !newRole.equalsIgnoreCase("ADMIN"))) {
            return new ResponseEntity<>("Role must be STUDENT or ADMIN", HttpStatus.BAD_REQUEST);
        }

        existing.setRole(newRole.toUpperCase());
        studentRepository.save(existing);
        return ResponseEntity.ok(existing);
    }

    // 4. Delete a Student
    // DELETE http://localhost:8081/api/admin/students/{id}
    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return new ResponseEntity<>("Student not found", HttpStatus.NOT_FOUND);
        }
        try {
            studentRepository.deleteById(id);
            return ResponseEntity.ok("Student deleted successfully");
        } catch (Exception e) {
            return new ResponseEntity<>(
                    "Cannot delete student because they have linked skills, requests, or feedback.",
                    HttpStatus.BAD_REQUEST);
        }
    }
}