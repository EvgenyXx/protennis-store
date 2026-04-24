package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.CreateProductRequest;
import com.protennis.store.modules.product.dto.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNameAlreadyExistsException;
import com.protennis.store.modules.product.mapping.ProductMapper;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper mapper;
    private final ProductImageService productImageService;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        log.info("Creating product: name={}", request.getName());

        validateUniqueName(request.getName());

        Product product = mapper.toEntity(request);

        productImageService.attachImages(product, request.getImages());

        Product savedProduct = productRepository.save(product);

        log.info("Product created: id={}, name={}", savedProduct.getId(), savedProduct.getName());

        return mapper.toResponse(savedProduct);
    }

    private void validateUniqueName(String productName) {
        if (productRepository.existsByName(productName)) {
            log.warn("Product with name '{}' already exists", productName);
            throw new ProductNameAlreadyExistsException(productName);
        }
    }
}