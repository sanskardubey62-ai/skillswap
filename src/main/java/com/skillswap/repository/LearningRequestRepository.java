package com.skillswap.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skillswap.entity.LearningRequest;

@Repository
public interface LearningRequestRepository extends JpaRepository<LearningRequest, Long> {

    // Jo requests student ko receive hui hain
    List<LearningRequest> findByReceiverId(Long receiverId);

    // Jo requests student ko receive hui hain aur unka status specific hai (e.g., PENDING)
    List<LearningRequest> findByReceiverIdAndStatusIgnoreCase(Long receiverId, String status);

    // Jo requests student ne bheji hain
    List<LearningRequest> findBySenderId(Long senderId);

    // Jo requests student ne bheji hain aur unka status specific hai
    List<LearningRequest> findBySenderIdAndStatusIgnoreCase(Long senderId, String status);

    // Completed (ya kisi bhi status ke) exchanges jahan student sender ya receiver ho
    @Query("SELECT lr FROM LearningRequest lr WHERE (lr.sender.id = :studentId OR lr.receiver.id = :studentId) AND UPPER(lr.status) = UPPER(:status)")
    List<LearningRequest> findByStudentIdAndStatus(@Param("studentId") Long studentId, @Param("status") String status);
}