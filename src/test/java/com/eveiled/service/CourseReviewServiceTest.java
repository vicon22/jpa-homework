package com.eveiled.service;

import com.eveiled.model.Course;
import com.eveiled.model.CourseReview;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.CourseReviewRepository;
import com.eveiled.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseReviewServiceTest {

    @Mock
    private CourseReviewRepository courseReviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseReviewService courseReviewService;

    private User student;
    private Course course;
    private CourseReview review;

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

        review = new CourseReview();
        review.setId(1L);
        review.setStudent(student);
        review.setCourse(course);
        review.setRating(5);
        review.setComment("Great course!");
        review.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateReview_Success() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(courseReviewRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(1L)).thenReturn(student);
        when(courseRepository.getReferenceById(1L)).thenReturn(course);
        when(courseReviewRepository.save(any(CourseReview.class))).thenReturn(review);

        // When
        CourseReview result = courseReviewService.createReview(1L, 1L, 5, "Great course!");

        // Then
        assertNotNull(result);
        assertEquals(5, result.getRating());
        assertEquals("Great course!", result.getComment());
        verify(courseReviewRepository, times(1)).findByStudentIdAndCourseId(1L, 1L);
        verify(courseReviewRepository, times(1)).save(any(CourseReview.class));
    }

    @Test
    void testCreateReview_InvalidRating() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            courseReviewService.createReview(1L, 1L, 6, "Great course!");
        });
        verify(courseReviewRepository, never()).save(any(CourseReview.class));
    }

    @Test
    void testCreateReview_StudentNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            courseReviewService.createReview(1L, 1L, 5, "Great course!");
        });
        verify(userRepository, times(1)).existsById(1L);
        verify(courseReviewRepository, never()).save(any(CourseReview.class));
    }

    @Test
    void testCreateReview_CourseNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            courseReviewService.createReview(1L, 1L, 5, "Great course!");
        });
        verify(courseRepository, times(1)).existsById(1L);
        verify(courseReviewRepository, never()).save(any(CourseReview.class));
    }

    @Test
    void testCreateReview_AlreadyReviewed() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(courseReviewRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.of(review));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            courseReviewService.createReview(1L, 1L, 5, "Great course!");
        });
        verify(courseReviewRepository, times(1)).findByStudentIdAndCourseId(1L, 1L);
        verify(courseReviewRepository, never()).save(any(CourseReview.class));
    }

    @Test
    void testGetReviewById_Success() {
        // Given
        when(courseReviewRepository.findById(1L)).thenReturn(Optional.of(review));

        // When
        Optional<CourseReview> result = courseReviewService.getReviewById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(review.getId(), result.get().getId());
        verify(courseReviewRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAverageRatingByCourse() {
        // Given
        when(courseReviewRepository.findAverageRatingByCourseId(1L)).thenReturn(4.5);

        // When
        Double result = courseReviewService.getAverageRatingByCourse(1L);

        // Then
        assertNotNull(result);
        assertEquals(4.5, result);
        verify(courseReviewRepository, times(1)).findAverageRatingByCourseId(1L);
    }

    @Test
    void testGetAverageRatingByCourse_NoReviews() {
        // Given
        when(courseReviewRepository.findAverageRatingByCourseId(1L)).thenReturn(null);

        // When
        Double result = courseReviewService.getAverageRatingByCourse(1L);

        // Then
        assertNotNull(result);
        assertEquals(0.0, result);
        verify(courseReviewRepository, times(1)).findAverageRatingByCourseId(1L);
    }
}

