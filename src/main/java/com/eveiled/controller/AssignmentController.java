package com.eveiled.controller;

import com.eveiled.dto.GradeSubmissionRequest;
import com.eveiled.dto.SubmitAssignmentRequest;
import com.eveiled.model.Assignment;
import com.eveiled.model.Submission;
import com.eveiled.service.AssignmentService;
import com.eveiled.service.SubmissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentController.class);
    
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;

    @Autowired
    public AssignmentController(AssignmentService assignmentService, SubmissionService submissionService) {
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Assignment> getAssignmentById(@PathVariable Long id) {
        logger.info("Getting assignment with id: {}", id);
        return assignmentService.getAssignmentById(id)
                .map(assignment -> new ResponseEntity<>(assignment, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<Assignment>> getAssignmentsByLesson(@PathVariable Long lessonId) {
        logger.info("Getting assignments for lesson: {}", lessonId);
        List<Assignment> assignments = assignmentService.getAssignmentsByLesson(lessonId);
        return new ResponseEntity<>(assignments, HttpStatus.OK);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Submission> submitAssignment(
            @PathVariable Long id,
            @RequestBody SubmitAssignmentRequest request) {
        logger.info("Submitting assignment {} by student {}", id, request.getStudentId());
        Submission submission = submissionService.submitAssignment(
                request.getStudentId(),
                id,
                request.getContent(),
                request.getFilePath()
        );
        return new ResponseEntity<>(submission, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<Submission>> getSubmissionsByAssignment(@PathVariable Long id) {
        logger.info("Getting submissions for assignment: {}", id);
        List<Submission> submissions = submissionService.getSubmissionsByAssignment(id);
        return new ResponseEntity<>(submissions, HttpStatus.OK);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Submission>> getSubmissionsByStudent(@PathVariable Long studentId) {
        logger.info("Getting submissions for student: {}", studentId);
        List<Submission> submissions = submissionService.getSubmissionsByStudent(studentId);
        return new ResponseEntity<>(submissions, HttpStatus.OK);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<Submission> gradeSubmission(
            @PathVariable Long id,
            @RequestBody GradeSubmissionRequest request) {
        logger.info("Grading submission {} with score {}", id, request.getScore());
        Submission submission = submissionService.gradeSubmission(
                id,
                request.getScore(),
                request.getFeedback()
        );
        return new ResponseEntity<>(submission, HttpStatus.OK);
    }
}

