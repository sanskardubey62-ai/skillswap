package com.skillswap.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entity.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByStudentId(Long studentId);

    List<Skill> findByStudentIdAndSkillTypeIgnoreCase(Long studentId, String skillType);

    List<Skill> findBySkillNameContainingIgnoreCase(String skillName);

    List<Skill> findBySkillNameContainingIgnoreCaseAndSkillTypeIgnoreCase(String skillName, String skillType);
}