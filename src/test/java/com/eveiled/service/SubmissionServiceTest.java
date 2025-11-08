package com.eveiled.service;

import com.eveiled.model.Assignment;
import com.eveiled.model.Lesson;
import com.eveiled.model.Submission;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.AssignmentRepository;
import com.eveiled.repository.SubmissionRepository;
import com.eveiled.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @InjectMocks
    private SubmissionService submissionService;

    private User student;
    private Assignment assignment;
    private Submission submission;

    @BeforeEach
    void setUp() {
        student = new User();
        student.setId(1L);
        student.setName("Student");
        student.setEmail("student@example.com");
        student.setRole(UserRole.STUDENT);

        Lesson lesson = new Lesson();
        lesson.setId(1L);
        lesson.setTitle("Test Lesson");

        assignment = new Assignment();
        assignment.setId(1L);
        assignment.setTitle("Test Assignment");
        assignment.setLesson(lesson);

        submission = new Submission();
        submission.setId(1L);
        submission.setStudent(student);
        submission.setAssignment(assignment);
        submission.setContent("My solution");
        submission.setSubmittedAt(LocalDateTime.now());
    }

    @Test
    void testSubmitAssignment_Success() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(assignmentRepository.existsById(1L)).thenReturn(true);
        when(submissionRepository.existsByStudentIdAndAssignmentId(1L, 1L)).thenReturn(false);
        when(userRepository.getReferenceById(1L)).thenReturn(student);
        when(assignmentRepository.getReferenceById(1L)).thenReturn(assignment);
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        // When
        Submission result = submissionService.submitAssignment(
                1L,
                1L,
                "My solution",
                "/path/to/file"
        );

        // Then
        assertNotNull(result);
        assertEquals("My solution", result.getContent());
        verify(submissionRepository, times(1)).existsByStudentIdAndAssignmentId(1L, 1L);
        verify(submissionRepository, times(1)).save(any(Submission.class));
    }

    @Test
    void testSubmitAssignment_StudentNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitAssignment(1L, 1L, "Solution", null);
        });
        verify(userRepository, times(1)).existsById(1L);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void testSubmitAssignment_AssignmentNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(assignmentRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitAssignment(1L, 1L, "Solution", null);
        });
        verify(assignmentRepository, times(1)).existsById(1L);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void testSubmitAssignment_AlreadySubmitted() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(assignmentRepository.existsById(1L)).thenReturn(true);
        when(submissionRepository.existsByStudentIdAndAssignmentId(1L, 1L)).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitAssignment(1L, 1L, "Solution", null);
        });
        verify(submissionRepository, times(1)).existsByStudentIdAndAssignmentId(1L, 1L);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void testGetSubmissionById_Success() {
        // Given
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        // When
        Optional<Submission> result = submissionService.getSubmissionById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(submission.getId(), result.get().getId());
        verify(submissionRepository, times(1)).findById(1L);
    }

    @Test
    void testGetSubmissionsByStudent() {
        // Given
        when(submissionRepository.findByStudentId(1L)).thenReturn(Arrays.asList(submission));

        // When
        List<Submission> result = submissionService.getSubmissionsByStudent(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(submissionRepository, times(1)).findByStudentId(1L);
    }

    @Test
    void testGetSubmissionsByAssignment() {
        // Given
        when(submissionRepository.findByAssignmentId(1L)).thenReturn(Arrays.asList(submission));

        // When
        List<Submission> result = submissionService.getSubmissionsByAssignment(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(submissionRepository, times(1)).findByAssignmentId(1L);
    }

    @Test
    void testGradeSubmission_Success() {
        // Given
        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        // When
        Submission result = submissionService.gradeSubmission(1L, 85, "Good work!");

        // Then
        assertNotNull(result);
        verify(submissionRepository, times(1)).findById(1L);
        verify(submissionRepository, times(1)).save(any(Submission.class));
    }

    @Test
    void testGradeSubmission_NotFound() {
        // Given
        when(submissionRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.gradeSubmission(1L, 85, "Good work!");
        });
        verify(submissionRepository, times(1)).findById(1L);
        verify(submissionRepository, never()).save(any(Submission.class));
    }
}

