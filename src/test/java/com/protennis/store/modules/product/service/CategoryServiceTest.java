package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.request.CategoryRequest;
import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.exception.CategoryAlreadyException;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    // 🔥 helper чтобы не дублировать
    private CategoryRequest buildRequest(String name) {
        CategoryRequest request = new CategoryRequest();
        request.setName(name);
        return request;
    }

    @Test
    void shouldCreateCategorySuccessfully() {
        CategoryRequest request = buildRequest("Ракетки");

        when(categoryRepository.existsByName("Ракетки")).thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category c = invocation.getArgument(0);
                    c.setId(1L);
                    return c;
                });

        CategoryResponse response = categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Ракетки", response.name());

        verify(categoryRepository).existsByName("Ракетки");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryAlreadyExists() {
        CategoryRequest request = buildRequest("Ракетки");

        when(categoryRepository.existsByName("Ракетки")).thenReturn(true);

        CategoryAlreadyException ex = assertThrows(
                CategoryAlreadyException.class,
                () -> categoryService.createCategory(request)
        );

        assertTrue(ex.getMessage().contains("Ракетки"));

        verify(categoryRepository).existsByName("Ракетки");
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldCallExistsBeforeSave() {
        CategoryRequest request = buildRequest("Мячи");

        when(categoryRepository.existsByName("Мячи")).thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenReturn(Category.builder()
                        .id(2L)
                        .name("Мячи")
                        .build());

        categoryService.createCategory(request);

        InOrder inOrder = inOrder(categoryRepository);
        inOrder.verify(categoryRepository).existsByName("Мячи");
        inOrder.verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void shouldPassCorrectDataToRepository() {
        CategoryRequest request = buildRequest("Клей");

        when(categoryRepository.existsByName("Клей")).thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        categoryService.createCategory(request);

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(captor.capture());

        Category saved = captor.getValue();

        assertEquals("Клей", saved.getName());
        assertNull(saved.getId()); // до сохранения id ещё нет
    }
}