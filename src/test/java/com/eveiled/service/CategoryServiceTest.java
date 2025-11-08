package com.eveiled.service;

import com.eveiled.model.Category;
import com.eveiled.repository.CategoryRepository;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Programming");
        category.setDescription("Programming courses");
    }

    @Test
    void testCreateCategory_Success() {
        // Given
        when(categoryRepository.existsByName("Programming")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // When
        Category result = categoryService.createCategory("Programming", "Programming courses");

        // Then
        assertNotNull(result);
        assertEquals("Programming", result.getName());
        verify(categoryRepository, times(1)).existsByName("Programming");
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void testCreateCategory_NameAlreadyExists() {
        // Given
        when(categoryRepository.existsByName("Programming")).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            categoryService.createCategory("Programming", "Programming courses");
        });
        verify(categoryRepository, times(1)).existsByName("Programming");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testGetCategoryById_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        // When
        Optional<Category> result = categoryService.getCategoryById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(category.getId(), result.get().getId());
        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllCategories() {
        // Given
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(category));

        // When
        List<Category> result = categoryService.getAllCategories();

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void testUpdateCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // When
        Category result = categoryService.updateCategory(1L, "Updated Name", "Updated Description");

        // Then
        assertNotNull(result);
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void testUpdateCategory_NotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            categoryService.updateCategory(1L, "Updated Name", "Updated Description");
        });
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testDeleteCategory_Success() {
        // Given
        when(categoryRepository.existsById(1L)).thenReturn(true);
        doNothing().when(categoryRepository).deleteById(1L);

        // When
        categoryService.deleteCategory(1L);

        // Then
        verify(categoryRepository, times(1)).existsById(1L);
        verify(categoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteCategory_NotFound() {
        // Given
        when(categoryRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            categoryService.deleteCategory(1L);
        });
        verify(categoryRepository, times(1)).existsById(1L);
        verify(categoryRepository, never()).deleteById(anyLong());
    }
}

