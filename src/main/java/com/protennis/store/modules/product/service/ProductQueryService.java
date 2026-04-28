package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
import com.protennis.store.modules.product.mapping.ProductMapper;
import com.protennis.store.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductQueryService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public Page<ProductCardResponse> getAll(int page, int size) {
        log.debug("Fetching products: page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCardResponse> result = productRepository.findAll(pageable)
                .map(productMapper::toCard);
        log.debug("Fetched {} products", result.getNumberOfElements());
        return result;
    }

    public ProductResponse findByProductId(Long productId) {
        return productRepository.findById(productId)
                .map(productMapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Product not found: id={}", productId);
                    return new ProductNotFoundException(productId);
                });
    }

    public Page<ProductCardResponse> getAll(Long categoryId, int page, int size) {
        log.debug("Fetching products: categoryId={}, page={}, size={}", categoryId, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCardResponse> result;

        if (categoryId != null) {
            result = productRepository
                    .findAllByCategory_Id(categoryId, pageable)
                    .map(productMapper::toCard);
        } else {
            result = productRepository
                    .findAll(pageable)
                    .map(productMapper::toCard);
        }
        return result;
    }

    // 🔍 ПОИСК по названию, бренду, описанию
    public Page<ProductCardResponse> search(String query, int page, int size) {
        log.debug("Searching products: query={}, page={}, size={}", query, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductCardResponse> result = productRepository
                .search(query, pageable)
                .map(productMapper::toCard);
        log.debug("Found {} products for query '{}'", result.getNumberOfElements(), query);
        return result;
    }
}