package com.eveiled.repository;

import com.eveiled.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudentId(Long studentId);
    List<Submission> findByAssignmentId(Long assignmentId);
    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
}

