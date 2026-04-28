package com.protennis.store.common.config;

import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.repository.CategoryRepository;
import com.protennis.store.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {

        if (categoryRepository.count() > 0) {
            log.info("Data already initialized");
            return;
        }

        log.info("Initializing categories and products...");

        // 🔹 категории
        Category rackets = categoryRepository.save(Category.builder().name("Основания").build());
        Category rubbers = categoryRepository.save(Category.builder().name("Накладки").build());
        Category shoes = categoryRepository.save(Category.builder().name("Кроссовки").build());
        Category balls = categoryRepository.save(Category.builder().name("Мячи").build());
        Category glue = categoryRepository.save(Category.builder().name("Клей").build());

        // 🔹 продукты
        productRepository.saveAll(List.of(
                Product.builder()
                        .name("Butterfly Viscaria")
                        .price(BigDecimal.valueOf(150))
                        .stock(10)
                        .category(rackets)
                        .build(),

                Product.builder()
                        .name("DHS Hurricane 3")
                        .price(BigDecimal.valueOf(40))
                        .stock(20)
                        .category(rubbers)
                        .build(),

                Product.builder()
                        .name("Asics Gel Blade")
                        .price(BigDecimal.valueOf(120))
                        .stock(5)
                        .category(shoes)
                        .build(),

                Product.builder()
                        .name("DHS 3-star balls")
                        .price(BigDecimal.valueOf(10))
                        .stock(50)
                        .category(balls)
                        .build(),

                Product.builder()
                        .name("Butterfly Free Chack")
                        .price(BigDecimal.valueOf(15))
                        .stock(15)
                        .category(glue)
                        .build()
        ));

        log.info("Data initialization completed");
    }
}