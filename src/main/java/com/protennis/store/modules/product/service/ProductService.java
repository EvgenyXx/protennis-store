package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.exception.ProductNameAlreadyExistsException;
import com.protennis.store.modules.product.exception.ProductNotFoundException;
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
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper mapper;
    private final ProductImageService productImageService;
    private final CategoryQueryService categoryQueryService;

    public ProductResponse createProduct(CreateProductRequest request) {
        validateUniqueName(request.getName());

        Product product = mapper.toEntity(request);

        // 🔥 категория ОБЯЗАТЕЛЬНА
        product.setCategory(
                categoryQueryService.findById(request.getCategoryId())
        );

        productImageService.attachImages(product, request.getImages());

        return mapper.toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = findByProductId(id);

        if (request.getName() != null &&
                !request.getName().equals(product.getName())) {
            validateUniqueName(request.getName());
        }

        mapper.updateProduct(request, product);

        // 🔥 частичное обновление категории
        if (request.getCategoryId() != null) {
            product.setCategory(
                    categoryQueryService.findById(request.getCategoryId())
            );
        }

        if (request.getImages() != null) {
            productImageService.attachImages(product, request.getImages());
        }

        return mapper.toResponse(productRepository.save(product));
    }

    public void removeImage(Long productId, Long imageId) {
        Product product = findByProductId(productId);
        productImageService.removeImage(product, imageId);
    }

    private Product findByProductId(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void validateUniqueName(String name) {
        if (name != null && productRepository.existsByName(name)) {
            throw new ProductNameAlreadyExistsException(name);
        }
    }
}