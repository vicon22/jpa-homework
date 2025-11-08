package com.eveiled.service;

import com.eveiled.model.Course;
import com.eveiled.model.Enrollment;
import com.eveiled.model.EnrollmentStatus;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.EnrollmentRepository;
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
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private User student;
    private Course course;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        student = new User();
        student.setId(1L);
        student.setName("Student");
        student.setEmail("student@example.com");
        student.setRole(UserRole.STUDENT);

        course = new Course();
        course.setId(1L);
        course.setTitle("Java Fundamentals");

        enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDateTime.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
    }

    @Test
    void testEnrollStudent_Success() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);
        when(userRepository.getReferenceById(1L)).thenReturn(student);
        when(courseRepository.getReferenceById(1L)).thenReturn(course);
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        // When
        Enrollment result = enrollmentService.enrollStudent(1L, 1L);

        // Then
        assertNotNull(result);
        assertEquals(EnrollmentStatus.ACTIVE, result.getStatus());
        verify(enrollmentRepository, times(1)).existsByStudentIdAndCourseId(1L, 1L);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void testEnrollStudent_StudentNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.enrollStudent(1L, 1L);
        });
        verify(userRepository, times(1)).existsById(1L);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void testEnrollStudent_CourseNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.enrollStudent(1L, 1L);
        });
        verify(courseRepository, times(1)).existsById(1L);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void testEnrollStudent_AlreadyEnrolled() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.enrollStudent(1L, 1L);
        });
        verify(enrollmentRepository, times(1)).existsByStudentIdAndCourseId(1L, 1L);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void testGetEnrollmentById_Success() {
        // Given
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));

        // When
        Optional<Enrollment> result = enrollmentService.getEnrollmentById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(enrollment.getId(), result.get().getId());
        verify(enrollmentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetEnrollmentsByStudent() {
        // Given
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(Arrays.asList(enrollment));

        // When
        List<Enrollment> result = enrollmentService.getEnrollmentsByStudent(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(enrollmentRepository, times(1)).findByStudentId(1L);
    }

    @Test
    void testGetEnrollmentsByCourse() {
        // Given
        when(enrollmentRepository.findByCourseId(1L)).thenReturn(Arrays.asList(enrollment));

        // When
        List<Enrollment> result = enrollmentService.getEnrollmentsByCourse(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(enrollmentRepository, times(1)).findByCourseId(1L);
    }

    @Test
    void testUpdateEnrollmentStatus_Success() {
        // Given
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);

        // When
        Enrollment result = enrollmentService.updateEnrollmentStatus(1L, EnrollmentStatus.COMPLETED);

        // Then
        assertNotNull(result);
        verify(enrollmentRepository, times(1)).findById(1L);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void testUpdateEnrollmentStatus_NotFound() {
        // Given
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.updateEnrollmentStatus(1L, EnrollmentStatus.COMPLETED);
        });
        verify(enrollmentRepository, times(1)).findById(1L);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void testCancelEnrollment_Success() {
        // Given
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        doNothing().when(enrollmentRepository).delete(any(Enrollment.class));

        // When
        enrollmentService.cancelEnrollment(1L);

        // Then
        verify(enrollmentRepository, times(1)).findById(1L);
        verify(enrollmentRepository, times(1)).delete(any(Enrollment.class));
    }

    @Test
    void testCancelEnrollment_NotFound() {
        // Given
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.cancelEnrollment(1L);
        });
        verify(enrollmentRepository, times(1)).findById(1L);
        verify(enrollmentRepository, never()).delete(any(Enrollment.class));
    }
}

