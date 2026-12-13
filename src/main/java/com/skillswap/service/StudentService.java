package com.skillswap.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.skillswap.entity.student;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Dependency Injection
    public StudentService(StudentRepository studentRepository,
                          SkillRepository skillRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Naya student register karna
    public student registerStudent(student newStudent) {
        if (studentRepository.existsByEmail(newStudent.getEmail())) {
            throw new RuntimeException("Email already registered: " + newStudent.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(newStudent.getPassword());
        newStudent.setPassword(encodedPassword);

        return studentRepository.save(newStudent);
    }

    // 2. Saare students ki list laana
    public List<student> getAllStudents() {
        return studentRepository.findAll();
    }

    // 3. ID se ek student dhoondhna
    public student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    // 4. Student details update karna
    public student updateStudent(Long id, student updatedStudent) {
        student existingStudent = getStudentById(id);

        if (!existingStudent.getEmail().equals(updatedStudent.getEmail())
                && studentRepository.existsByEmail(updatedStudent.getEmail())) {
            throw new RuntimeException("Email already in use: " + updatedStudent.getEmail());
        }

        existingStudent.setName(updatedStudent.getName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setDepartment(updatedStudent.getDepartment());

        if (updatedStudent.getPassword() != null && !updatedStudent.getPassword().isBlank()) {
            existingStudent.setPassword(passwordEncoder.encode(updatedStudent.getPassword()));
        }

        return studentRepository.save(existingStudent);
    }

    // 5. Student delete karna
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    // 6. Students search karna: Skill (TEACH), Department, aur Learning Interest (LEARN)
    public List<student> searchStudents(String skill, String department, String interest) {
        boolean hasSkill = skill != null && !skill.isBlank();
        boolean hasDept = department != null && !department.isBlank();
        boolean hasInterest = interest != null && !interest.isBlank();

        if (!hasSkill && !hasDept && !hasInterest) {
            return studentRepository.findAll();
        }

        List<student> candidates = hasDept
                ? studentRepository.findByDepartmentContainingIgnoreCase(department.trim())
                : studentRepository.findAll();

        if (hasSkill) {
            Set<Long> teachStudentIds = skillRepository
                    .findBySkillNameContainingIgnoreCaseAndSkillTypeIgnoreCase(skill.trim(), "TEACH")
                    .stream()
                    .map(s -> s.getStudent().getId())
                    .collect(Collectors.toSet());

            candidates = candidates.stream()
                    .filter(st -> teachStudentIds.contains(st.getId()))
                    .collect(Collectors.toList());
        }

        if (hasInterest) {
            Set<Long> learnStudentIds = skillRepository
                    .findBySkillNameContainingIgnoreCaseAndSkillTypeIgnoreCase(interest.trim(), "LEARN")
                    .stream()
                    .map(s -> s.getStudent().getId())
                    .collect(Collectors.toSet());

            candidates = candidates.stream()
                    .filter(st -> learnStudentIds.contains(st.getId()))
                    .collect(Collectors.toList());
        }

        return candidates;
    }
}