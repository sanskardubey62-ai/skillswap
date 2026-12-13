package com.skillswap.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.entity.student;
import com.skillswap.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1. Register a new student
    // POST http://localhost:8081/api/students/register
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody student newStudent) {
        try {
            student savedStudent = studentService.registerStudent(newStudent);
            return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Get all students
    // GET http://localhost:8081/api/students
    @GetMapping
    public ResponseEntity<List<student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // 3. Search students by skill, department, or learning interest
    // GET http://localhost:8081/api/students/search?skill=Java&department=IT&interest=Python
    @GetMapping("/search")
    public ResponseEntity<List<student>> searchStudents(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String interest) {
        return ResponseEntity.ok(studentService.searchStudents(skill, department, interest));
    }

    // 4. Get a single student by ID
    // GET http://localhost:8081/api/students/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        try {
            student foundStudent = studentService.getStudentById(id);
            return ResponseEntity.ok(foundStudent);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    // 5. Update a student by ID
    // PUT http://localhost:8081/api/students/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody student updatedStudent) {
        try {
            student savedStudent = studentService.updateStudent(id, updatedStudent);
            return ResponseEntity.ok(savedStudent);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // 6. Delete a student by ID
    // DELETE http://localhost:8081/api/students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok("Student deleted successfully");
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}