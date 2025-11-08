package com.eveiled.service;

import com.eveiled.model.Assignment;
import com.eveiled.model.Lesson;
import com.eveiled.repository.AssignmentRepository;
import com.eveiled.repository.LessonRepository;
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
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private LessonRepository lessonRepository;

    @InjectMocks
    private AssignmentService assignmentService;

    private Lesson lesson;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        lesson = new Lesson();
        lesson.setId(1L);
        lesson.setTitle("Test Lesson");

        assignment = new Assignment();
        assignment.setId(1L);
        assignment.setTitle("Test Assignment");
        assignment.setDescription("Complete this assignment");
        assignment.setDueDate(LocalDateTime.now().plusDays(7));
        assignment.setMaxScore(100);
        assignment.setLesson(lesson);
    }

    @Test
    void testCreateAssignment_Success() {
        // Given
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(assignment);

        // When
        Assignment result = assignmentService.createAssignment(
                1L,
                "Test Assignment",
                "Complete this assignment",
                LocalDateTime.now().plusDays(7),
                100
        );

        // Then
        assertNotNull(result);
        assertEquals("Test Assignment", result.getTitle());
        verify(lessonRepository, times(1)).findById(1L);
        verify(assignmentRepository, times(1)).save(any(Assignment.class));
    }

    @Test
    void testCreateAssignment_LessonNotFound() {
        // Given
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            assignmentService.createAssignment(
                    1L,
                    "Test Assignment",
                    "Description",
                    LocalDateTime.now(),
                    100
            );
        });
        verify(lessonRepository, times(1)).findById(1L);
        verify(assignmentRepository, never()).save(any(Assignment.class));
    }

    @Test
    void testGetAssignmentById_Success() {
        // Given
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));

        // When
        Optional<Assignment> result = assignmentService.getAssignmentById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(assignment.getId(), result.get().getId());
        verify(assignmentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAssignmentsByLesson() {
        // Given
        when(assignmentRepository.findByLessonId(1L)).thenReturn(Arrays.asList(assignment));

        // When
        List<Assignment> result = assignmentService.getAssignmentsByLesson(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(assignmentRepository, times(1)).findByLessonId(1L);
    }

    @Test
    void testUpdateAssignment_Success() {
        // Given
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(assignmentRepository.save(any(Assignment.class))).thenReturn(assignment);

        // When
        Assignment result = assignmentService.updateAssignment(
                1L,
                "Updated Assignment",
                "Updated Description",
                LocalDateTime.now().plusDays(14),
                150
        );

        // Then
        assertNotNull(result);
        verify(assignmentRepository, times(1)).findById(1L);
        verify(assignmentRepository, times(1)).save(any(Assignment.class));
    }

    @Test
    void testUpdateAssignment_NotFound() {
        // Given
        when(assignmentRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            assignmentService.updateAssignment(
                    1L,
                    "Updated Assignment",
                    "Description",
                    LocalDateTime.now(),
                    100
            );
        });
        verify(assignmentRepository, times(1)).findById(1L);
        verify(assignmentRepository, never()).save(any(Assignment.class));
    }

    @Test
    void testDeleteAssignment_Success() {
        // Given
        when(assignmentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(assignmentRepository).deleteById(1L);

        // When
        assignmentService.deleteAssignment(1L);

        // Then
        verify(assignmentRepository, times(1)).existsById(1L);
        verify(assignmentRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteAssignment_NotFound() {
        // Given
        when(assignmentRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            assignmentService.deleteAssignment(1L);
        });
        verify(assignmentRepository, times(1)).existsById(1L);
        verify(assignmentRepository, never()).deleteById(anyLong());
    }
}

