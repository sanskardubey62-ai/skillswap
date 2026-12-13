package com.skillswap.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skillswap.entity.LearningRequest;
import com.skillswap.entity.student;
import com.skillswap.repository.LearningRequestRepository;
import com.skillswap.repository.StudentRepository;

@Service
public class LearningRequestService {

    private final LearningRequestRepository learningRequestRepository;
    private final StudentRepository studentRepository;

    public LearningRequestService(LearningRequestRepository learningRequestRepository,
                                  StudentRepository studentRepository) {
        this.learningRequestRepository = learningRequestRepository;
        this.studentRepository = studentRepository;
    }

    // 1. Learning request bhejna
    public LearningRequest sendRequest(String senderEmail, Long receiverId, String skillName, String message) {
        student sender = studentRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        student receiver = studentRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found with id: " + receiverId));

        if (sender.getId().equals(receiver.getId())) {
            throw new RuntimeException("You cannot send a learning request to yourself");
        }

        LearningRequest request = new LearningRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setSkillName(skillName);
        request.setMessage(message);
        request.setStatus("PENDING");

        return learningRequestRepository.save(request);
    }

    // 2. Request accept karna (sirf receiver kar sakta hai)
    public LearningRequest acceptRequest(Long requestId, String receiverEmail) {
        LearningRequest request = learningRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Learning request not found with id: " + requestId));

        if (!request.getReceiver().getEmail().equals(receiverEmail)) {
            throw new RuntimeException("Only the receiver can accept this request");
        }

        if (!request.getStatus().equalsIgnoreCase("PENDING")) {
            throw new RuntimeException("Only PENDING requests can be accepted");
        }

        request.setStatus("ACCEPTED");
        return learningRequestRepository.save(request);
    }

    // 3. Request reject karna (sirf receiver kar sakta hai)
    public LearningRequest rejectRequest(Long requestId, String receiverEmail) {
        LearningRequest request = learningRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Learning request not found with id: " + requestId));

        if (!request.getReceiver().getEmail().equals(receiverEmail)) {
            throw new RuntimeException("Only the receiver can reject this request");
        }

        if (!request.getStatus().equalsIgnoreCase("PENDING")) {
            throw new RuntimeException("Only PENDING requests can be rejected");
        }

        request.setStatus("REJECTED");
        return learningRequestRepository.save(request);
    }

    // 4. Learning exchange complete mark karna (sender ya receiver kar sakta hai)
    public LearningRequest completeRequest(Long requestId, String studentEmail) {
        LearningRequest request = learningRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Learning request not found with id: " + requestId));

        boolean isParticipant = request.getSender().getEmail().equals(studentEmail)
                || request.getReceiver().getEmail().equals(studentEmail);

        if (!isParticipant) {
            throw new RuntimeException("You are not part of this learning exchange");
        }

        if (!request.getStatus().equalsIgnoreCase("ACCEPTED")) {
            throw new RuntimeException("Only ACCEPTED requests can be marked as COMPLETED");
        }

        request.setStatus("COMPLETED");
        return learningRequestRepository.save(request);
    }

    // 5. Pending requests dekhna (jo student ko receive hui hain)
    public List<LearningRequest> getPendingRequests(String studentEmail) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return learningRequestRepository.findByReceiverIdAndStatusIgnoreCase(foundStudent.getId(), "PENDING");
    }

    // 6. Completed learning exchanges dekhna
    public List<LearningRequest> getCompletedExchanges(String studentEmail) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return learningRequestRepository.findByStudentIdAndStatus(foundStudent.getId(), "COMPLETED");
    }

    // 7. Bheji hui aur mili hui saari requests dekhna
    public List<LearningRequest> getSentRequests(String studentEmail) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return learningRequestRepository.findBySenderId(foundStudent.getId());
    }

    public List<LearningRequest> getReceivedRequests(String studentEmail) {
        student foundStudent = studentRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return learningRequestRepository.findByReceiverId(foundStudent.getId());
    }
}