package com.skillswap.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillswap.entity.student;

@Repository
public interface StudentRepository extends JpaRepository<student, Long> {

    Optional<student> findByEmail(String email);

    boolean existsByEmail(String email);

    List<student> findByDepartmentContainingIgnoreCase(String department);
}