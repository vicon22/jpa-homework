package com.eveiled.service;

import com.eveiled.model.Submission;
import com.eveiled.repository.AssignmentRepository;
import com.eveiled.repository.SubmissionRepository;
import com.eveiled.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;

    @Autowired
    public SubmissionService(SubmissionRepository submissionRepository, UserRepository userRepository,
                             AssignmentRepository assignmentRepository) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public Submission submitAssignment(Long studentId, Long assignmentId, String content, String filePath) {
        if (!userRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found with id: " + studentId);
        }
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new IllegalArgumentException("Assignment not found with id: " + assignmentId);
        }
        if (submissionRepository.existsByStudentIdAndAssignmentId(studentId, assignmentId)) {
            throw new IllegalArgumentException("Student has already submitted this assignment");
        }

        Submission submission = new Submission();
        submission.setStudent(userRepository.getReferenceById(studentId));
        submission.setAssignment(assignmentRepository.getReferenceById(assignmentId));
        submission.setContent(content);
        submission.setFilePath(filePath);
        submission.setSubmittedAt(LocalDateTime.now());
        return submissionRepository.save(submission);
    }

    public Optional<Submission> getSubmissionById(Long id) {
        return submissionRepository.findById(id);
    }

    public List<Submission> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    public Submission gradeSubmission(Long id, Integer score, String feedback) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found with id: " + id));
        submission.setScore(score);
        submission.setFeedback(feedback);
        return submissionRepository.save(submission);
    }
}

