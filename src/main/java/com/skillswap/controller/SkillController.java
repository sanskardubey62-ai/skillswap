package com.skillswap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entity.Skill;
import com.skillswap.service.SkillService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    // 1. Add Skill
    // POST http://localhost:8081/api/skills
    @PostMapping
    public ResponseEntity<?> addSkill(@Valid @RequestBody Skill skill, Authentication authentication) {
        try {
            Skill savedSkill = skillService.addSkill(authentication.getName(), skill);
            return new ResponseEntity<>(savedSkill, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Display All Skills
    // GET http://localhost:8081/api/skills
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    // 3. Display Logged-in Student's Skills
    // GET http://localhost:8081/api/skills/my
    @GetMapping("/my")
    public ResponseEntity<List<Skill>> getMySkills(Authentication authentication) {
        return ResponseEntity.ok(skillService.getMySkills(authentication.getName()));
    }

    // 4. Display Skills of a Specific Student
    // GET http://localhost:8081/api/skills/student/{studentId}
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Skill>> getSkillsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(skillService.getSkillsByStudentId(studentId));
    }

    // 5. Search Skills (e.g. /api/skills/search?name=java&type=TEACH)
    // GET http://localhost:8081/api/skills/search
    @GetMapping("/search")
    public ResponseEntity<List<Skill>> searchSkills(
            @RequestParam String name,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(skillService.searchSkills(name, type));
    }

    // 6. Update Skill
    // PUT http://localhost:8081/api/skills/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSkill(
            @PathVariable Long id,
            @Valid @RequestBody Skill updatedSkill,
            Authentication authentication) {
        try {
            Skill savedSkill = skillService.updateSkill(id, authentication.getName(), updatedSkill);
            return ResponseEntity.ok(savedSkill);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 7. Delete Skill
    // DELETE http://localhost:8081/api/skills/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSkill(@PathVariable Long id, Authentication authentication) {
        try {
            skillService.deleteSkill(id, authentication.getName());
            return ResponseEntity.ok("Skill deleted successfully");
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}