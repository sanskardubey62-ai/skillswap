package com.skillswap.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.skillswap.dto.RecommendationDTO;
import com.skillswap.entity.Skill;
import com.skillswap.entity.student;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.StudentRepository;

@Service
public class RecommendationService {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final RestClient restClient;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    public RecommendationService(StudentRepository studentRepository, SkillRepository skillRepository) {
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
        this.restClient = RestClient.create();
    }

    public List<RecommendationDTO> getRecommendations(String studentEmail) {
        student currentStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Skill> mySkills = skillRepository.findByStudentId(currentStudent.getId());
        List<String> myTeach = extractSkillNames(mySkills, "TEACH");
        List<String> myLearn = extractSkillNames(mySkills, "LEARN");

        List<student> allStudents = studentRepository.findAll();
        List<RecommendationDTO> recommendations = new ArrayList<>();

        for (student candidate : allStudents) {
            if (candidate.getId().equals(currentStudent.getId())) {
                continue;
            }

            List<Skill> candidateSkills = skillRepository.findByStudentId(candidate.getId());
            List<String> theirTeach = extractSkillNames(candidateSkills, "TEACH");
            List<String> theirLearn = extractSkillNames(candidateSkills, "LEARN");

            int score = 0;
            List<String> matchReasons = new ArrayList<>();

            for (String learnSkill : myLearn) {
                if (containsIgnoreCase(theirTeach, learnSkill)) {
                    score += 3;
                    matchReasons.add("Can teach you " + learnSkill);
                }
            }

            for (String teachSkill : myTeach) {
                if (containsIgnoreCase(theirLearn, teachSkill)) {
                    score += 3;
                    matchReasons.add("Wants to learn " + teachSkill + " from you");
                }
            }

            if (currentStudent.getDepartment().equalsIgnoreCase(candidate.getDepartment())) {
                score += 1;
                matchReasons.add("Same department (" + candidate.getDepartment() + ")");
            }

            if (score > 0) {
                String fallbackReason = String.join("; ", matchReasons) + ".";
                String poweredBy = "Smart Matching Algorithm (Fallback)";
                String finalReason = fallbackReason;

                if (geminiApiKey != null && !geminiApiKey.isBlank()) {
                    String aiReason = callGeminiAi(
                            currentStudent.getName(), myTeach, myLearn,
                            candidate.getName(), theirTeach, theirLearn
                    );
                    if (aiReason != null && !aiReason.isBlank()) {
                        finalReason = aiReason;
                        poweredBy = "Google Gemini AI";
                    }
                }

                recommendations.add(new RecommendationDTO(
                        candidate.getId(),
                        candidate.getName(),
                        candidate.getEmail(),
                        candidate.getDepartment(),
                        theirTeach,
                        theirLearn,
                        score,
                        finalReason,
                        poweredBy
                ));
            }
        }

        recommendations.sort(Comparator.comparingInt(RecommendationDTO::getMatchScore).reversed());
        return recommendations;
    }

    private List<String> extractSkillNames(List<Skill> skills, String type) {
        return skills.stream()
                .filter(s -> s.getSkillType().equalsIgnoreCase(type))
                .map(Skill::getSkillName)
                .collect(Collectors.toList());
    }

    private boolean containsIgnoreCase(List<String> list, String target) {
        for (String item : list) {
            if (item.equalsIgnoreCase(target)
                    || item.toLowerCase().contains(target.toLowerCase())
                    || target.toLowerCase().contains(item.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String callGeminiAi(String myName, List<String> myTeach, List<String> myLearn,
                                String partnerName, List<String> theirTeach, List<String> theirLearn) {
        try {
            String prompt = "You are a student skill-exchange mentor. In 2 short sentences, explain why "
                    + partnerName + " (teaches: " + theirTeach + ", wants to learn: " + theirLearn
                    + ") is a good learning partner for " + myName
                    + " (teaches: " + myTeach + ", wants to learn: " + myLearn + ").";

            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="
                    + geminiApiKey.trim();

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            Map<?, ?> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey("candidates")) {
                List<?> candidates = (List<?>) response.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map<?, ?> firstCandidate = (Map<?, ?>) candidates.get(0);
                    Map<?, ?> content = (Map<?, ?>) firstCandidate.get("content");
                    List<?> parts = (List<?>) content.get("parts");
                    if (parts != null && !parts.isEmpty()) {
                        Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);
                        return firstPart.get("text").toString().trim();
                    }
                }
            }
        } catch (Exception e) {
            // Free-tier limit ya network error par fallback use hoga
        }
        return null;
    }
}