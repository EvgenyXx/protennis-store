package com.protennis.store.modules.product.service;

import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImageService {

    public void attachImages(Product product, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            log.debug("No images provided for product");
            return;
        }

        log.debug("Attaching {} images to product", imageUrls.size());

        for (int i = 0; i < imageUrls.size(); i++) {
            ProductImage image = ProductImage.builder()
                    .url(imageUrls.get(i))
                    .sortOrder(i)
                    .product(product)
                    .build();

            product.getImages().add(image);
        }
    }
}