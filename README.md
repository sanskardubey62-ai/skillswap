# SkillSwap – AI-Powered Student Skill Exchange Platform

SkillSwap is a full-stack web application that enables students to exchange skills through peer-to-peer learning. Students can list skills they can **TEACH** or want to **LEARN**, search for mentors, get AI-powered skill recommendations, send learning requests, and submit ratings and feedback.

---

## Features

- **Authentication & Security:** Student registration, login with BCrypt password hashing, and stateless JWT authentication with role-based access (`STUDENT`, `ADMIN`).
- **Skill Management:** Add, view, update, and delete `TEACH` and `LEARN` skills with proficiency levels.
- **Student & Mentor Search:** Filter students by skill, department, or interest.
- **Learning Request Workflow:** Send, accept, reject, and complete skill exchange requests.
- **AI Skill Recommendations:** Matches students using a skill-exchange scoring algorithm enhanced with Google Gemini AI explanations (with automatic fallback).
- **Ratings & Feedback:** Rate mentors (1–5 stars), leave comments, and view average mentor ratings.
- **Admin Dashboard:** View platform statistics and manage student roles and accounts.

---

## Tech Stack

- **Backend:** Java 18, Spring Boot 4.2.0, Spring Security, JWT (`jjwt 0.12.6`), Spring Data JPA
- **Database:** MySQL (`skillswap`)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **AI Integration:** Google Gemini API (`gemini-2.0-flash`) via Spring `RestClient`
- **Build Tool:** Maven

---

## Project Structure

```text
src/main/java/com/skillswap/
├── SkillswapApplication.java
├── config/          # SecurityConfig
├── controller/      # Auth, Student, Skill, LearningRequest, Recommendation, Feedback, Admin
├── dto/             # LoginRequest, AuthResponse, RecommendationDTO
├── entity/          # student, Skill, LearningRequest, Feedback
├── repository/      # JPA Repositories
├── security/        # JwtUtil, CustomUserDetailsService, JwtAuthenticationFilter
└── service/         # Business logic & Gemini AI integration

src/main/resources/
├── application.properties
└── static/          # index.html, register.html, login.html, dashboard.html,
                     # profile.html, skills.html, search.html, recommendations.html,
                     # requests.html, feedback.html, admin.html, css/, js/