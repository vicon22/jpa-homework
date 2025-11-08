package com.eveiled.service;

import com.eveiled.exception.ResourceNotFoundException;
import com.eveiled.model.Category;
import com.eveiled.model.Course;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.CategoryRepository;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CourseService courseService;

    private User teacher;
    private Category category;
    private Course course;

    @BeforeEach
    void setUp() {
        teacher = new User();
        teacher.setId(1L);
        teacher.setName("Teacher");
        teacher.setEmail("teacher@example.com");
        teacher.setRole(UserRole.TEACHER);

        category = new Category();
        category.setId(1L);
        category.setName("Programming");

        course = new Course();
        course.setId(1L);
        course.setTitle("Java Fundamentals");
        course.setDescription("Learn Java");
        course.setTeacher(teacher);
        course.setCategory(category);
        course.setDurationHours(40);
        course.setStartDate(LocalDate.now());
    }

    @Test
    void testCreateCourse_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        // When
        Course created = courseService.createCourse(
                "Java Fundamentals",
                "Learn Java",
                1L,
                1L,
                40,
                LocalDate.now()
        );

        // Then
        assertNotNull(created);
        assertEquals("Java Fundamentals", created.getTitle());
        verify(userRepository, times(1)).findById(1L);
        verify(categoryRepository, times(1)).findById(1L);
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void testCreateCourse_TeacherNotFound() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.createCourse(
                    "Java Fundamentals",
                    "Learn Java",
                    1L,
                    1L,
                    40,
                    LocalDate.now()
            );
        });
        verify(userRepository, times(1)).findById(1L);
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void testCreateCourse_CategoryNotFound() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.createCourse(
                    "Java Fundamentals",
                    "Learn Java",
                    1L,
                    1L,
                    40,
                    LocalDate.now()
            );
        });
        verify(userRepository, times(1)).findById(1L);
        verify(categoryRepository, times(1)).findById(1L);
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void testGetCourseById_Success() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        // When
        Optional<Course> result = courseService.getCourseById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(course.getId(), result.get().getId());
        verify(courseRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllCourses() {
        // Given
        when(courseRepository.findAll()).thenReturn(Arrays.asList(course));

        // When
        List<Course> result = courseService.getAllCourses();

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(courseRepository, times(1)).findAll();
    }

    @Test
    void testGetCoursesByTeacher() {
        // Given
        when(courseRepository.findByTeacherId(1L)).thenReturn(Arrays.asList(course));

        // When
        List<Course> result = courseService.getCoursesByTeacher(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(courseRepository, times(1)).findByTeacherId(1L);
    }

    @Test
    void testUpdateCourse_Success() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        // When
        Course updated = courseService.updateCourse(
                1L,
                "Updated Title",
                "Updated Description",
                50
        );

        // Then
        assertNotNull(updated);
        verify(courseRepository, times(1)).findById(1L);
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void testUpdateCourse_NotFound() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.updateCourse(1L, "Updated Title", "Updated Description", 50);
        });
        verify(courseRepository, times(1)).findById(1L);
        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void testDeleteCourse_Success() {
        // Given
        when(courseRepository.existsById(1L)).thenReturn(true);
        doNothing().when(courseRepository).deleteById(1L);

        // When
        courseService.deleteCourse(1L);

        // Then
        verify(courseRepository, times(1)).existsById(1L);
        verify(courseRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteCourse_NotFound() {
        // Given
        when(courseRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            courseService.deleteCourse(1L);
        });
        verify(courseRepository, times(1)).existsById(1L);
        verify(courseRepository, never()).deleteById(anyLong());
    }
}

