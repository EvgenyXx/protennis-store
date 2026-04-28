package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.request.CategoryRequest;
import com.protennis.store.modules.product.dto.response.CategoryResponse;
import com.protennis.store.modules.product.exception.CategoryAlreadyException;
import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    //todo сделать тесты
    public CategoryResponse createCategory(CategoryRequest request) {

        log.debug("Creating category: name={}", request.getName());

        checkingUniqueName(request.getName());

        Category category = Category.builder()
                .name(request.getName())
                .build();

        Category saved = categoryRepository.save(category);

        log.info("Category created: id={}, name={}", saved.getId(), saved.getName());

        return new CategoryResponse(
                saved.getId(),
                saved.getName()
        );
    }



    private void checkingUniqueName(String name) {
        if (categoryRepository.existsByName(name)) {
            log.warn("Category already exists: name={}", name);
            throw new CategoryAlreadyException(name);
        }
    }
}