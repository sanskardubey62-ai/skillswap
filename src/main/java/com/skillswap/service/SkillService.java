package com.skillswap.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skillswap.entity.Skill;
import com.skillswap.entity.student;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.StudentRepository;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final StudentRepository studentRepository;

    public SkillService(SkillRepository skillRepository, StudentRepository studentRepository) {
        this.skillRepository = skillRepository;
        this.studentRepository = studentRepository;
    }

    // 1. Logged-in student ke liye nayi skill add karna
    public Skill addSkill(String studentEmail, Skill skill) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        String type = skill.getSkillType().trim().toUpperCase();
        if (!type.equals("TEACH") && !type.equals("LEARN")) {
            throw new RuntimeException("Skill type must be TEACH or LEARN");
        }

        skill.setSkillType(type);
        skill.setStudent(foundStudent);
        return skillRepository.save(skill);
    }

    // 2. Saari skills dikhana
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    // 3. Logged-in student ki apni skills dikhana
    public List<Skill> getMySkills(String studentEmail) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return skillRepository.findByStudentId(foundStudent.getId());
    }

    // 4. Kisi bhi student ki skills uski ID se dikhana
    public List<Skill> getSkillsByStudentId(Long studentId) {
        return skillRepository.findByStudentId(studentId);
    }

    // 5. Skill search karna (optional filter: TEACH ya LEARN)
    public List<Skill> searchSkills(String skillName, String skillType) {
        if (skillType != null && !skillType.isBlank()) {
            return skillRepository.findBySkillNameContainingIgnoreCaseAndSkillTypeIgnoreCase(skillName, skillType.trim());
        }
        return skillRepository.findBySkillNameContainingIgnoreCase(skillName);
    }

    // 6. Apni skill update karna
    public Skill updateSkill(Long skillId, String studentEmail, Skill updatedSkill) {
        Skill existingSkill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skillId));

        if (!existingSkill.getStudent().getEmail().equals(studentEmail)) {
            throw new RuntimeException("You can only update your own skills");
        }

        String type = updatedSkill.getSkillType().trim().toUpperCase();
        if (!type.equals("TEACH") && !type.equals("LEARN")) {
            throw new RuntimeException("Skill type must be TEACH or LEARN");
        }

        existingSkill.setSkillName(updatedSkill.getSkillName());
        existingSkill.setSkillType(type);
        existingSkill.setProficiencyLevel(updatedSkill.getProficiencyLevel());
        existingSkill.setDescription(updatedSkill.getDescription());

        return skillRepository.save(existingSkill);
    }

    // 7. Apni skill delete karna
    public void deleteSkill(Long skillId, String studentEmail) {
        Skill existingSkill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skillId));

        if (!existingSkill.getStudent().getEmail().equals(studentEmail)) {
            throw new RuntimeException("You can only delete your own skills");
        }

        skillRepository.delete(existingSkill);
    }
}