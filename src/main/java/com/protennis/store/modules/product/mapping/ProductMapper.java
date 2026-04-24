package com.protennis.store.modules.product.mapping;

import com.protennis.store.modules.product.dto.CreateProductRequest;
import com.protennis.store.modules.product.dto.ProductResponse;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "images", ignore = true) // ❗ руками
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "images", expression = "java(mapImages(product))")
    ProductResponse toResponse(Product product);

    default List<String> mapImages(Product product) {
        if (product.getImages() == null) return List.of();
        return product.getImages()
                .stream()
                .map(ProductImage::getUrl)
                .toList();
    }
}