package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.exception.CategoryNotFoundException;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryQueryService {

    private final CategoryRepository categoryRepository;

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.debug("Category not found, id={}", id);
                    return new CategoryNotFoundException(id);
                });
    }

    public List<CategoryResponse> findAll() {
        log.debug("Fetching all categories");

        List<CategoryResponse> result = categoryRepository.findAll()
                .stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();

        log.debug("Fetched {} categories", result.size());
        return result;
    }
}