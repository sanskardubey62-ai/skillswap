package com.skillswap.dto;

import java.util.List;

public class RecommendationDTO {

    private Long studentId;
    private String studentName;
    private String email;
    private String department;
    private List<String> skillsTheyCanTeach;
    private List<String> skillsTheyWantToLearn;
    private int matchScore;
    private String reason;
    private String poweredBy;

    public RecommendationDTO() {
    }

    public RecommendationDTO(Long studentId, String studentName, String email, String department,
                             List<String> skillsTheyCanTeach, List<String> skillsTheyWantToLearn,
                             int matchScore, String reason, String poweredBy) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.skillsTheyCanTeach = skillsTheyCanTeach;
        this.skillsTheyWantToLearn = skillsTheyWantToLearn;
        this.matchScore = matchScore;
        this.reason = reason;
        this.poweredBy = poweredBy;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public List<String> getSkillsTheyCanTeach() {
        return skillsTheyCanTeach;
    }

    public void setSkillsTheyCanTeach(List<String> skillsTheyCanTeach) {
        this.skillsTheyCanTeach = skillsTheyCanTeach;
    }

    public List<String> getSkillsTheyWantToLearn() {
        return skillsTheyWantToLearn;
    }

    public void setSkillsTheyWantToLearn(List<String> skillsTheyWantToLearn) {
        this.skillsTheyWantToLearn = skillsTheyWantToLearn;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = matchScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPoweredBy() {
        return poweredBy;
    }

    public void setPoweredBy(String poweredBy) {
        this.poweredBy = poweredBy;
    }
}