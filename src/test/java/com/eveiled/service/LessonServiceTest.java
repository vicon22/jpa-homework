package com.eveiled.service;

import com.eveiled.model.Lesson;
import com.eveiled.model.Module;
import com.eveiled.repository.LessonRepository;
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
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private LessonService lessonService;

    private Module module;
    private Lesson lesson;

    @BeforeEach
    void setUp() {
        module = new Module();
        module.setId(1L);
        module.setTitle("Introduction to Java");

        lesson = new Lesson();
        lesson.setId(1L);
        lesson.setTitle("Variables and Data Types");
        lesson.setContent("Introduction to variables");
        lesson.setVideoUrl("http://example.com/video1");
        lesson.setOrderIndex(1);
        lesson.setModule(module);
    }

    @Test
    void testCreateLesson_Success() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        // When
        Lesson result = lessonService.createLesson(
                1L,
                "Variables and Data Types",
                "Introduction to variables",
                "http://example.com/video1",
                1
        );

        // Then
        assertNotNull(result);
        assertEquals("Variables and Data Types", result.getTitle());
        verify(moduleRepository, times(1)).findById(1L);
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void testCreateLesson_ModuleNotFound() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            lessonService.createLesson(1L, "Title", "Content", "http://example.com", 1);
        });
        verify(moduleRepository, times(1)).findById(1L);
        verify(lessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void testGetLessonById_Success() {
        // Given
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));

        // When
        Optional<Lesson> result = lessonService.getLessonById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(lesson.getId(), result.get().getId());
        verify(lessonRepository, times(1)).findById(1L);
    }

    @Test
    void testGetLessonsByModule() {
        // Given
        when(lessonRepository.findByModuleIdOrderByOrderIndex(1L)).thenReturn(Arrays.asList(lesson));

        // When
        List<Lesson> result = lessonService.getLessonsByModule(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(lessonRepository, times(1)).findByModuleIdOrderByOrderIndex(1L);
    }

    @Test
    void testUpdateLesson_Success() {
        // Given
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        // When
        Lesson result = lessonService.updateLesson(
                1L,
                "Updated Title",
                "Updated Content",
                "http://example.com/updated",
                2
        );

        // Then
        assertNotNull(result);
        verify(lessonRepository, times(1)).findById(1L);
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void testUpdateLesson_NotFound() {
        // Given
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            lessonService.updateLesson(1L, "Updated Title", "Content", "http://example.com", 1);
        });
        verify(lessonRepository, times(1)).findById(1L);
        verify(lessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void testDeleteLesson_Success() {
        // Given
        when(lessonRepository.existsById(1L)).thenReturn(true);
        doNothing().when(lessonRepository).deleteById(1L);

        // When
        lessonService.deleteLesson(1L);

        // Then
        verify(lessonRepository, times(1)).existsById(1L);
        verify(lessonRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteLesson_NotFound() {
        // Given
        when(lessonRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            lessonService.deleteLesson(1L);
        });
        verify(lessonRepository, times(1)).existsById(1L);
        verify(lessonRepository, never()).deleteById(anyLong());
    }
}

