package com.protennis.store.modules.product.mapping;

import com.protennis.store.modules.product.dto.request.CreateProductRequest;
import com.protennis.store.modules.product.dto.request.UpdateProductRequest;
import com.protennis.store.modules.product.dto.response.ProductCardResponse;
import com.protennis.store.modules.product.dto.response.ProductResponse;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import org.mapstruct.*;

import java.util.List;
@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "category", ignore = true)
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "images", expression = "java(mapImages(product))")
    @Mapping(target = "category", source = "category.name")
    @Mapping(target = "stock", source = "stock")
    ProductResponse toResponse(Product product);

    // 🔥 ВОТ ПРАВИЛЬНО
    @Mapping(target = "mainImage", expression = "java(getFirstImage(product))")
    ProductCardResponse toCard(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "category", ignore = true)
    void updateProduct(UpdateProductRequest request, @MappingTarget Product product);

    default List<String> mapImages(Product product) {
        if (product.getImages() == null) return List.of();
        return product.getImages()
                .stream()
                .map(ProductImage::getUrl)
                .toList();
    }

    default String getFirstImage(Product product) {
        if (product.getImages() == null || product.getImages().isEmpty()) {
            return null;
        }
        return product.getImages().get(0).getUrl();
    }
}