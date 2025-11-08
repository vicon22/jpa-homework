package com.eveiled.service;

import com.eveiled.exception.ResourceNotFoundException;
import com.eveiled.model.Course;
import com.eveiled.model.Module;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.ModuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModuleServiceTest {

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private ModuleService moduleService;

    private Course course;
    private Module module;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setTitle("Java Fundamentals");

        module = new Module();
        module.setId(1L);
        module.setTitle("Introduction to Java");
        module.setDescription("Basics of Java");
        module.setOrderIndex(1);
        module.setCourse(course);
    }

    @Test
    void testCreateModule_Success() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(moduleRepository.save(any(Module.class))).thenReturn(module);

        // When
        Module result = moduleService.createModule(1L, "Introduction to Java", "Basics", 1);

        // Then
        assertNotNull(result);
        assertEquals("Introduction to Java", result.getTitle());
        verify(courseRepository, times(1)).findById(1L);
        verify(moduleRepository, times(1)).save(any(Module.class));
    }

    @Test
    void testCreateModule_CourseNotFound() {
        // Given
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            moduleService.createModule(1L, "Introduction to Java", "Basics", 1);
        });
        verify(courseRepository, times(1)).findById(1L);
        verify(moduleRepository, never()).save(any(Module.class));
    }

    @Test
    void testGetModuleById_Success() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));

        // When
        Optional<Module> result = moduleService.getModuleById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(module.getId(), result.get().getId());
        verify(moduleRepository, times(1)).findById(1L);
    }

    @Test
    void testGetModulesByCourse() {
        // Given
        when(moduleRepository.findByCourseIdOrderByOrderIndex(1L)).thenReturn(Arrays.asList(module));

        // When
        List<Module> result = moduleService.getModulesByCourse(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(moduleRepository, times(1)).findByCourseIdOrderByOrderIndex(1L);
    }

    @Test
    void testUpdateModule_Success() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(moduleRepository.save(any(Module.class))).thenReturn(module);

        // When
        Module result = moduleService.updateModule(1L, "Updated Title", "Updated Description", 2);

        // Then
        assertNotNull(result);
        verify(moduleRepository, times(1)).findById(1L);
        verify(moduleRepository, times(1)).save(any(Module.class));
    }

    @Test
    void testUpdateModule_NotFound() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            moduleService.updateModule(1L, "Updated Title", "Updated Description", 2);
        });
        verify(moduleRepository, times(1)).findById(1L);
        verify(moduleRepository, never()).save(any(Module.class));
    }

    @Test
    void testDeleteModule_Success() {
        // Given
        when(moduleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(moduleRepository).deleteById(1L);

        // When
        moduleService.deleteModule(1L);

        // Then
        verify(moduleRepository, times(1)).existsById(1L);
        verify(moduleRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteModule_NotFound() {
        // Given
        when(moduleRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            moduleService.deleteModule(1L);
        });
        verify(moduleRepository, times(1)).existsById(1L);
        verify(moduleRepository, never()).deleteById(anyLong());
    }
}

