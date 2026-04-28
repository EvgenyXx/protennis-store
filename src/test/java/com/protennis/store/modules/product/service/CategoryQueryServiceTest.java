package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.exception.CategoryNotFoundException;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryQueryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryQueryService service;

    @Test
    void findById_success() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Ракетки");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        Category result = service.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Ракетки", result.getName());
        verify(categoryRepository).findById(1L);
    }

    @Test
    void findById_notFound_shouldThrow() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> service.findById(1L));

        verify(categoryRepository).findById(1L);
    }

    @Test
    void findAll_shouldReturnAllCategories() {
        // given
        Category category1 = new Category();
        category1.setId(1L);
        category1.setName("Ракетки");

        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Мячи");

        Category category3 = new Category();
        category3.setId(3L);
        category3.setName("Клей");

        List<Category> categories = List.of(category1, category2, category3);

        when(categoryRepository.findAll()).thenReturn(categories);

        // when
        List<CategoryResponse> result = service.findAll();

        // then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals("Ракетки", result.get(0).name());
        assertEquals(2L, result.get(1).id());
        assertEquals("Мячи", result.get(1).name());
        assertEquals(3L, result.get(2).id());
        assertEquals("Клей", result.get(2).name());

        verify(categoryRepository).findAll();
    }

    @Test
    void findAll_shouldReturnEmptyList() {
        // given
        when(categoryRepository.findAll()).thenReturn(List.of());

        // when
        List<CategoryResponse> result = service.findAll();

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(categoryRepository).findAll();
    }

    @Test
    void findAll_shouldReturnSingleCategory() {
        // given
        Category category = new Category();
        category.setId(1L);
        category.setName("Ракетки");

        when(categoryRepository.findAll()).thenReturn(List.of(category));

        // when
        List<CategoryResponse> result = service.findAll();

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals("Ракетки", result.get(0).name());

        verify(categoryRepository).findAll();
    }

    @Test
    void findById_shouldReturnDifferentCategories() {
        // given
        Category category1 = new Category();
        category1.setId(1L);
        category1.setName("Ракетки");

        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Мячи");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category1));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category2));

        // when
        Category result1 = service.findById(1L);
        Category result2 = service.findById(2L);

        // then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(1L, result1.getId());
        assertEquals("Ракетки", result1.getName());
        assertEquals(2L, result2.getId());
        assertEquals("Мячи", result2.getName());

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).findById(2L);
    }

    @Test
    void findAll_shouldReturnCorrectOrder() {
        // given
        Category category1 = new Category();
        category1.setId(1L);
        category1.setName("Ракетки");

        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("Мячи");

        when(categoryRepository.findAll()).thenReturn(List.of(category1, category2));

        // when
        List<CategoryResponse> result = service.findAll();

        // then
        assertEquals("Ракетки", result.get(0).name());
        assertEquals("Мячи", result.get(1).name());

        verify(categoryRepository).findAll();
    }
}